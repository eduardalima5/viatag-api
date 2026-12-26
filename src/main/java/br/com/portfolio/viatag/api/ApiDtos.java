package br.com.portfolio.viatag.api;

import br.com.portfolio.viatag.domain.MovementType;
import br.com.portfolio.viatag.domain.TagStatus;
import br.com.portfolio.viatag.domain.AutoRechargeStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record NewVehicle(
            @NotBlank @Pattern(regexp = "[A-Za-z]{3}[0-9][A-Za-z0-9][0-9]{2}", message = "Placa brasileira invalida") String plate,
            @NotBlank String brand, @NotBlank String model) {
    }

    public record VehicleView(UUID id, String plate, String brand, String model) {
    }

    public record TagView(UUID id, String code, UUID vehicleId, TagStatus status) {
    }

    public record WalletView(UUID tagId, BigDecimal balance) {
    }

    public record RechargeRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotBlank @Size(max = 80) String reference) {
    }

    public record TollRequest(
            @NotNull UUID tagId,
            @NotBlank @Size(max = 80) String eventId,
            @NotBlank @Size(max = 120) String plaza,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount) {
    }

    public record MovementView(UUID id, MovementType type, String reference, BigDecimal amount,
            BigDecimal balanceAfter, String location, Instant createdAt, boolean replayed) {
    }

    public record AutoRechargeSettingsRequest(
            @NotNull Boolean enabled,

            @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal threshold,

            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal rechargeAmount) {
    }

    public record AutoRechargeSettingsView(
            UUID tagId,
            boolean enabled,
            BigDecimal threshold,
            BigDecimal rechargeAmount) {
    }

    public record AutoRechargeRequestView(
            UUID id,
            UUID tagId,
            UUID triggerMovementId,
            BigDecimal amount,
            AutoRechargeStatus status,
            Instant createdAt) {
    }

}