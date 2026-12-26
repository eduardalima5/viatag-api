package br.com.portfolio.viatag.api;

import br.com.portfolio.viatag.api.ApiDtos.*;
import br.com.portfolio.viatag.service.ViaTagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ViaTagController {
    private final ViaTagService service;

    public ViaTagController(ViaTagService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public java.util.Map<String, String> health() {
        return java.util.Map.of("status", "ok");
    }

    @PostMapping("/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleView createVehicle(@Valid @RequestBody NewVehicle request) {
        return service.createVehicle(request);
    }

    @PostMapping("/vehicles/{vehicleId}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagView createTag(@PathVariable UUID vehicleId) {
        return service.createTag(vehicleId);
    }

    @PatchMapping("/tags/{tagId}/activate")
    public TagView activateTag(@PathVariable UUID tagId) {
        return service.activateTag(tagId);
    }

    @GetMapping("/tags/{tagId}")
    public TagView getTag(@PathVariable UUID tagId) {
        return service.getTag(tagId);
    }

    @GetMapping("/tags/{tagId}/wallet")
    public WalletView getWallet(@PathVariable UUID tagId) {
        return service.getWallet(tagId);
    }

    @GetMapping("/tags/{tagId}/movements")
    public List<MovementView> movements(@PathVariable UUID tagId) {
        return service.listMovements(tagId);
    }

    @PostMapping("/tags/{tagId}/recharges")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementView recharge(@PathVariable UUID tagId, @Valid @RequestBody RechargeRequest request) {
        return service.recharge(tagId, request);
    }

    @PutMapping("/tags/{tagId}/auto-recharge-settings")
    public AutoRechargeSettingsView configureAutoRecharge(
            @PathVariable UUID tagId,
            @Valid @RequestBody AutoRechargeSettingsRequest request) {
        return service.configureAutoRecharge(tagId, request);
    }

    @GetMapping("/tags/{tagId}/auto-recharge-settings")
    public AutoRechargeSettingsView getAutoRechargeSettings(
            @PathVariable UUID tagId) {
        return service.getAutoRechargeSettings(tagId);
    }

    @PostMapping("/toll-passages")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementView chargeToll(@Valid @RequestBody TollRequest request) {
        return service.chargeToll(request);
    }

    @GetMapping("/tags/{tagId}/auto-recharge-requests")
    public List<AutoRechargeRequestView> listAutoRechargeRequests(
            @PathVariable UUID tagId) {
        return service.listAutoRechargeRequests(tagId);
    }

    @PostMapping("/auto-recharge-requests/{requestId}/confirm")
    public MovementView confirmAutoRecharge(
            @PathVariable UUID requestId) {
        return service.confirmAutoRecharge(requestId);
    }

}
