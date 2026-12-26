package br.com.portfolio.viatag.service;

import br.com.portfolio.viatag.api.ApiDtos.*;
import br.com.portfolio.viatag.domain.*;
import br.com.portfolio.viatag.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ViaTagService {
    private final VehicleRepository vehicles;
    private final TagRepository tags;
    private final WalletRepository wallets;
    private final WalletMovementRepository movements;
    private final AutoRechargeSettingsRepository autoRechargeSettings;
    private final AutoRechargeRequestRepository autoRechargeRequests;

    public ViaTagService(
            VehicleRepository vehicles,
            TagRepository tags,
            WalletRepository wallets,
            WalletMovementRepository movements,
            AutoRechargeSettingsRepository autoRechargeSettings,
            AutoRechargeRequestRepository autoRechargeRequests) {
        this.vehicles = vehicles;
        this.tags = tags;
        this.wallets = wallets;
        this.movements = movements;
        this.autoRechargeSettings = autoRechargeSettings;
        this.autoRechargeRequests = autoRechargeRequests;
    }

    @Transactional
    public VehicleView createVehicle(NewVehicle request) {
        String plate = request.plate().toUpperCase();
        if (vehicles.existsByPlate(plate)) {
            throw new DomainException(HttpStatus.CONFLICT, "Placa ja cadastrada");
        }
        Vehicle saved = vehicles.save(new Vehicle(plate, request.brand().trim(), request.model().trim()));
        return new VehicleView(saved.getId(), saved.getPlate(), saved.getBrand(), saved.getModel());
    }

    @Transactional
    public TagView createTag(UUID vehicleId) {
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Veiculo nao encontrado"));
        if (tags.existsByVehicle_Id(vehicleId)) {
            throw new DomainException(HttpStatus.CONFLICT, "Veiculo ja possui TAG");
        }
        String code = "VT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        Tag saved = tags.save(new Tag(code, vehicle));
        wallets.save(new Wallet(saved));
        return toTag(saved);
    }

    @Transactional
    public TagView activateTag(UUID tagId) {
        Tag tag = findTag(tagId);
        tag.activate();
        return toTag(tag);
    }

    @Transactional(readOnly = true)
    public TagView getTag(UUID tagId) {
        return toTag(findTag(tagId));
    }

    @Transactional(readOnly = true)
    public WalletView getWallet(UUID tagId) {
        Wallet wallet = wallets.findByTag_Id(tagId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Carteira nao encontrada"));
        return new WalletView(tagId, wallet.getBalance());
    }

    @Transactional(readOnly = true)
    public List<MovementView> listMovements(UUID tagId) {
        if (!tags.existsById(tagId)) {
            throw new DomainException(HttpStatus.NOT_FOUND, "TAG nao encontrada");
        }
        return movements.findByWallet_Tag_IdOrderByCreatedAtDesc(tagId).stream()
                .map(m -> toMovement(m, false)).toList();
    }

    @Transactional
    public AutoRechargeSettingsView configureAutoRecharge(
            UUID tagId,
            AutoRechargeSettingsRequest request) {
        Tag tag = findTag(tagId);

        BigDecimal threshold = validateThreshold(request.threshold());

        BigDecimal amount = validateAmount(request.rechargeAmount());

        AutoRechargeSettings settings = autoRechargeSettings.findByTag_Id(tagId)
                .orElseGet(() -> new AutoRechargeSettings(
                        tag,
                        request.enabled(),
                        threshold,
                        amount));

        settings.update(
                request.enabled(),
                threshold,
                amount);

        AutoRechargeSettings saved = autoRechargeSettings.save(settings);

        return toAutoRechargeSettings(saved);
    }

    @Transactional(readOnly = true)
    public AutoRechargeSettingsView getAutoRechargeSettings(
            UUID tagId) {
        findTag(tagId);

        AutoRechargeSettings settings = autoRechargeSettings.findByTag_Id(tagId)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND,
                        "Configuracao de recarga automatica nao encontrada"));

        return toAutoRechargeSettings(settings);
    }

    private BigDecimal validateThreshold(BigDecimal threshold) {
        if (threshold == null || threshold.signum() < 0) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "Saldo minimo nao pode ser negativo");
        }

        try {
            return threshold.setScale(
                    2,
                    java.math.RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new DomainException(
                    HttpStatus.BAD_REQUEST,
                    "Saldo minimo com mais de duas casas decimais");
        }
    }

    private AutoRechargeSettingsView toAutoRechargeSettings(
            AutoRechargeSettings settings) {
        return new AutoRechargeSettingsView(
                settings.getTag().getId(),
                settings.isEnabled(),
                settings.getThreshold(),
                settings.getRechargeAmount());
    }

    @Transactional
    public MovementView recharge(UUID tagId, RechargeRequest request) {
        BigDecimal amount = validateAmount(request.amount());
        String ref = "RECHARGE:" + request.reference().trim();
        MovementView replay = checkReplay(ref, tagId, amount, MovementType.RECHARGE);
        if (replay != null)
            return replay;

        Wallet wallet = lockedWallet(tagId);
        replay = checkReplay(ref, tagId, amount, MovementType.RECHARGE);
        if (replay != null)
            return replay;
        wallet.credit(amount);
        WalletMovement saved = movements.save(new WalletMovement(
                wallet, MovementType.RECHARGE, ref, amount, wallet.getBalance(), null));
        return toMovement(saved, false);
    }

    @Transactional
    public MovementView chargeToll(TollRequest request) {
        BigDecimal amount = validateAmount(request.amount());
        String ref = "TOLL:" + request.eventId().trim();
        MovementView replay = checkReplay(ref, request.tagId(), amount, MovementType.TOLL);
        if (replay != null)
            return replay;

        Tag tag = findTag(request.tagId());
        if (tag.getStatus() != TagStatus.ACTIVE) {
            throw new DomainException(HttpStatus.CONFLICT, "TAG nao esta ativa");
        }
        Wallet wallet = lockedWallet(request.tagId());
        replay = checkReplay(ref, request.tagId(), amount, MovementType.TOLL);
        if (replay != null)
            return replay;
        if (!MoneyRules.hasEnough(wallet.getBalance(), amount)) {
            throw new DomainException(HttpStatus.CONFLICT, "Saldo insuficiente");
        }

        wallet.debit(amount);

        WalletMovement saved = movements.save(
                new WalletMovement(
                        wallet,
                        MovementType.TOLL,
                        ref,
                        amount.negate(),
                        wallet.getBalance(),
                        request.plaza().trim()));

        // Verifica se deve gerar uma solicitacao
        // de recarga automatica.
        createAutoRechargeRequestIfNeeded(tag, wallet, saved);

        return toMovement(saved, false);

    }

    private Tag findTag(UUID tagId) {
        return tags.findById(tagId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "TAG nao encontrada"));
    }

    private Wallet lockedWallet(UUID tagId) {
        return wallets.findLockedByTagId(tagId)
                .orElseThrow(() -> new DomainException(HttpStatus.NOT_FOUND, "Carteira nao encontrada"));
    }

    private BigDecimal validateAmount(BigDecimal amount) {
        try {
            return MoneyRules.positiveAmount(amount);
        } catch (IllegalArgumentException ex) {
            throw new DomainException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    private MovementView checkReplay(String reference, UUID tagId, BigDecimal amount, MovementType type) {
        return movements.findByExternalReference(reference).map(m -> {
            boolean sameTag = m.getWallet().getTag().getId().equals(tagId);
            boolean sameType = m.getType() == type;
            boolean sameValue = m.getAmount().abs().compareTo(amount) == 0;
            if (!sameTag || !sameType || !sameValue) {
                throw new DomainException(HttpStatus.CONFLICT, "Referencia reutilizada com dados diferentes");
            }
            return toMovement(m, true);
        }).orElse(null);
    }

    private TagView toTag(Tag tag) {
        return new TagView(tag.getId(), tag.getCode(), tag.getVehicle().getId(), tag.getStatus());
    }

    private MovementView toMovement(WalletMovement m, boolean replayed) {
        return new MovementView(m.getId(), m.getType(), m.getExternalReference(),
                m.getAmount(), m.getBalanceAfter(), m.getLocation(), m.getCreatedAt(), replayed);
    }

    private void createAutoRechargeRequestIfNeeded(
            Tag tag,
            Wallet wallet,
            WalletMovement tollMovement) {
        autoRechargeSettings.findByTag_Id(tag.getId())
                .filter(AutoRechargeSettings::isEnabled)
                .filter(settings -> wallet.getBalance()
                        .compareTo(settings.getThreshold()) <= 0)
                .ifPresent(settings -> {

                    boolean hasPendingRequest = autoRechargeRequests.existsByTag_IdAndStatus(
                            tag.getId(),
                            AutoRechargeStatus.PENDING);

                    if (hasPendingRequest) {
                        return;
                    }

                    AutoRechargeRequest request = new AutoRechargeRequest(
                            tag,
                            tollMovement,
                            settings.getRechargeAmount());

                    autoRechargeRequests.save(request);
                });
    }

    @Transactional(readOnly = true)
    public List<AutoRechargeRequestView> listAutoRechargeRequests(UUID tagId) {

        findTag(tagId);

        return autoRechargeRequests
                .findByTag_IdOrderByCreatedAtDesc(tagId)
                .stream()
                .map(request -> new AutoRechargeRequestView(
                        request.getId(),
                        request.getTag().getId(),
                        request.getTriggerMovement().getId(),
                        request.getAmount(),
                        request.getStatus(),
                        request.getCreatedAt()))
                .toList();
    }

    @Transactional
    public MovementView confirmAutoRecharge(UUID requestId) {

        // 1. Buscar e bloquear a solicitacao
        AutoRechargeRequest request = autoRechargeRequests
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> new DomainException(
                        HttpStatus.NOT_FOUND,
                        "Solicitacao de recarga nao encontrada"));

        String reference = "RECHARGE:AUTO:" + requestId;

        // 2. Evitar creditar duas vezes
        if (request.getStatus() == AutoRechargeStatus.COMPLETED) {

            WalletMovement original = movements
                    .findByExternalReference(reference)
                    .orElseThrow(() -> new DomainException(
                            HttpStatus.CONFLICT,
                            "Movimentacao da recarga nao encontrada"));

            return toMovement(original, true);
        }

        // 3. Validar estado da solicitacao
        if (request.getStatus() != AutoRechargeStatus.PENDING) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "Solicitacao nao esta pendente");
        }

        // 4. Bloquear a carteira
        Wallet wallet = lockedWallet(
                request.getTag().getId());

        BigDecimal amount = validateAmount(
                request.getAmount());

        // 5. Creditar o valor
        wallet.credit(amount);

        // 6. Registrar a movimentacao
        WalletMovement movement = movements.saveAndFlush(
                new WalletMovement(
                        wallet,
                        MovementType.RECHARGE,
                        reference,
                        amount,
                        wallet.getBalance(),
                        null));

        // 7. Marcar como concluida
        request.markCompleted();

        return toMovement(movement, false);
    }

}
