
package br.com.portfolio.viatag.service;

import br.com.portfolio.viatag.api.ApiDtos.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AutoRechargeSettingsIntegrationTest {

    @Autowired
    private ViaTagService service;

    @Test
    void deveSalvarAtualizarEConsultarPreferencias() {

        // 1. Criar um veiculo
        var vehicle = service.createVehicle(
            new NewVehicle("AUT1B23", "Fiat", "Argo")
        );

        // 2. Criar uma TAG
        var tag = service.createTag(vehicle.id());

        // 3. Configurar recarga automatica
        var initial = service.configureAutoRecharge(
            tag.id(),
            new AutoRechargeSettingsRequest(
                true,
                new BigDecimal("20.00"),
                new BigDecimal("50.00")
            )
        );

        // 4. Verificar configuracoes
        assertTrue(initial.enabled());

        assertEquals(
            0,
            new BigDecimal("20.00")
                .compareTo(initial.threshold())
        );

        assertEquals(
            0,
            new BigDecimal("50.00")
                .compareTo(initial.rechargeAmount())
        );

        // 5. Atualizar configuracoes
        var updated = service.configureAutoRecharge(
            tag.id(),
            new AutoRechargeSettingsRequest(
                false,
                new BigDecimal("10.00"),
                new BigDecimal("30.00")
            )
        );

        // 6. Verificar atualizacao
        assertFalse(updated.enabled());

        assertEquals(
            0,
            new BigDecimal("10.00")
                .compareTo(
                    service.getAutoRechargeSettings(tag.id())
                        .threshold()
                )
        );

        // 7. Garantir que o saldo nao mudou
        assertEquals(
            0,
            BigDecimal.ZERO.compareTo(
                service.getWallet(tag.id()).balance()
            )
        );

        // 8. Garantir que nao houve movimentacao
        assertTrue(
            service.listMovements(tag.id()).isEmpty()
        );
    }
}
