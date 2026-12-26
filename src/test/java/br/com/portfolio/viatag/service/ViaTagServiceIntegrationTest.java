
package br.com.portfolio.viatag.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import br.com.portfolio.viatag.api.ApiDtos.*;
import br.com.portfolio.viatag.api.ApiDtos.NewVehicle;
import br.com.portfolio.viatag.api.ApiDtos.RechargeRequest;
import br.com.portfolio.viatag.api.ApiDtos.TollRequest;

@SpringBootTest
class ViaTagServiceIntegrationTest {

    @Autowired
    private ViaTagService service;

    @Test
    void deveProcessarPedagioSemCobrarDuasVezes() {

        // 1. Cadastrar veiculo
        var vehicle = service.createVehicle(
            new NewVehicle("TST1A23", "Fiat", "Argo")
        );

        // 2. Criar e ativar TAG
        var tag = service.createTag(vehicle.id());
        service.activateTag(tag.id());

        // 3. Recarregar R$ 50
        service.recharge(
            tag.id(),
            new RechargeRequest(
                new BigDecimal("50.00"),
                "RECARGA-TESTE-001"
            )
        );

        // 4. Criar passagem
        var request = new TollRequest(
            tag.id(),
            "PEDAGIO-TESTE-001",
            "Praca Teste",
            new BigDecimal("12.50")
        );

        // 5. Cobrar duas vezes
        var primeira = service.chargeToll(request);
        var segunda = service.chargeToll(request);

        // 6. Verificar idempotencia
        assertEquals(primeira.id(), segunda.id());
        assertFalse(primeira.replayed());
        assertTrue(segunda.replayed());

        // 7. Verificar saldo
        var wallet = service.getWallet(tag.id());

        assertEquals(
            0,
            new BigDecimal("37.50")
                .compareTo(wallet.balance())
        );

        // 8. Verificar historico
        assertEquals(
            2,
            service.listMovements(tag.id()).size()
        );

        // 9. Tentar cobrar sem saldo
        var erro = assertThrows(
            DomainException.class,
            () -> service.chargeToll(
                new TollRequest(
                    tag.id(),
                    "PEDAGIO-TESTE-002",
                    "Outra Praca",
                    new BigDecimal("50.00")
                )
            )
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatus());

        // 10. Confirmar saldo inalterado
        assertEquals(
            0,
            new BigDecimal("37.50")
                .compareTo(service.getWallet(tag.id()).balance())
        );
    }
}
