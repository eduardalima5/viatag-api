
package br.com.portfolio.viatag.service;

import br.com.portfolio.viatag.api.ApiDtos.*;
import br.com.portfolio.viatag.domain.AutoRechargeStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AutoRechargeRequestIntegrationTest {

    @Autowired
    private ViaTagService service;

    @Test
    void deveCriarApenasUmaSolicitacaoPendente() {

        // Cadastrar veiculo e ativar TAG
        var vehicle = service.createVehicle(
                new NewVehicle("REC1A26", "Honda", "Fit"));

        var tag = service.createTag(vehicle.id());
        service.activateTag(tag.id());

        // Configurar recarga automatica
        service.configureAutoRecharge(
                tag.id(),
                new AutoRechargeSettingsRequest(
                        true,
                        new BigDecimal("20.00"),
                        new BigDecimal("50.00")));

        // Adicionar saldo inicial
        service.recharge(
                tag.id(),
                new RechargeRequest(
                        new BigDecimal("50.00"),
                        "RECARGA-AUTO-TESTE-001"));

        // Cobrar pedágio: saldo fica em R$ 25
        service.chargeToll(
                new TollRequest(
                        tag.id(),
                        "PEDAGIO-AUTO-001",
                        "Praca A",
                        new BigDecimal("25.00")));

        // Ainda nao deve gerar solicitacao
        assertTrue(
                service.listAutoRechargeRequests(
                        tag.id()).isEmpty());

        // Cobrar mais R$ 10: saldo fica R$ 15
        var toll = new TollRequest(
                tag.id(),
                "PEDAGIO-AUTO-002",
                "Praca B",
                new BigDecimal("10.00"));

        service.chargeToll(toll);

        var requests = service.listAutoRechargeRequests(tag.id());

        assertEquals(1, requests.size());

        assertEquals(
                AutoRechargeStatus.PENDING,
                requests.get(0).status());

        assertEquals(
                0,
                new BigDecimal("50.00")
                        .compareTo(requests.get(0).amount()));

        // Repetir a mesma passagem
        var replay = service.chargeToll(toll);

        assertTrue(replay.replayed());

        // Nao deve criar outra solicitacao
        assertEquals(
                1,
                service.listAutoRechargeRequests(
                        tag.id()).size());

        // Ainda nao houve credito automatico
        assertEquals(
                0,
                new BigDecimal("15.00").compareTo(
                        service.getWallet(tag.id()).balance()));
    }

    @Test
    void deveConfirmarRecargaApenasUmaVez() {

        var vehicle = service.createVehicle(
                new NewVehicle("PAG1A26", "Honda", "Fit"));

        var tag = service.createTag(vehicle.id());
        service.activateTag(tag.id());

        service.configureAutoRecharge(
                tag.id(),
                new AutoRechargeSettingsRequest(
                        true,
                        new BigDecimal("20.00"),
                        new BigDecimal("50.00")));

        // Saldo inicial de R$ 30
        service.recharge(
                tag.id(),
                new RechargeRequest(
                        new BigDecimal("30.00"),
                        "RECARGA-CONFIRMACAO-001"));

        // Pedagio reduz saldo para R$ 15
        service.chargeToll(
                new TollRequest(
                        tag.id(),
                        "PEDAGIO-CONFIRMACAO-001",
                        "Praca Teste",
                        new BigDecimal("15.00")));

        var requests = service.listAutoRechargeRequests(
                tag.id());

        assertEquals(1, requests.size());

        var requestId = requests.get(0).id();

        // Primeira confirmacao
        var first = service.confirmAutoRecharge(requestId);

        assertFalse(first.replayed());

        // Segunda confirmacao
        var second = service.confirmAutoRecharge(requestId);

        assertTrue(second.replayed());
        assertEquals(first.id(), second.id());

        // Saldo deve ser 15 + 50 = 65
        assertEquals(
                0,
                new BigDecimal("65.00").compareTo(
                        service.getWallet(tag.id()).balance()));

        // Recarga manual + pedagio + recarga automatica
        assertEquals(
                3,
                service.listMovements(tag.id()).size());

        assertEquals(
                AutoRechargeStatus.COMPLETED,
                service.listAutoRechargeRequests(tag.id())
                        .get(0).status());
    }

}
