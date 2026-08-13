package com.example.demo.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReceivablePositionTest {

    private static final LocalDate DATA_BASE = LocalDate.of(2026, 9, 30);

    @Test
    void shouldClassifyOverdueAndUpcomingInstallments() {
        UUID receivableId = UUID.randomUUID();
        List<OpenInstallmentView> parcelas = List.of(
                new OpenInstallmentView(receivableId, installment("40.00", LocalDate.of(2026, 9, 1))),
                new OpenInstallmentView(receivableId, installment("150.00", LocalDate.of(2026, 10, 1)))
        );

        ReceivablePosition position = ReceivablePosition.calcular(parcelas, DATA_BASE, null);

        assertThat(position.totalVencido()).isEqualByComparingTo("40.00");
        assertThat(position.totalAVencer()).isEqualByComparingTo("150.00");
        assertThat(position.totalEmAberto()).isEqualByComparingTo(position.totalVencido().add(position.totalAVencer()));
        assertThat(position.quantidadeParcelasVencidas()).isEqualTo(1);
        assertThat(position.quantidadeTitulosEmAberto()).isEqualTo(1);
    }

    @Test
    void shouldIgnoreInstallmentsWithoutBalance() {
        UUID receivableId = UUID.randomUUID();
        Installment quitada = Installment.of(
                UUID.randomUUID(), 1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 1),
                new BigDecimal("100.00"), SituacaoParcela.RECEBIDO);
        List<OpenInstallmentView> parcelas = List.of(new OpenInstallmentView(receivableId, quitada));

        ReceivablePosition position = ReceivablePosition.calcular(parcelas, DATA_BASE, null);

        assertThat(position.totalEmAberto()).isEqualByComparingTo("0.00");
        assertThat(position.quantidadeTitulosEmAberto()).isZero();
        assertThat(position.quantidadeParcelasVencidas()).isZero();
    }

    @Test
    void shouldCountDistinctReceivablesOnly() {
        UUID receivableId = UUID.randomUUID();
        List<OpenInstallmentView> parcelas = List.of(
                new OpenInstallmentView(receivableId, installment("10.00", LocalDate.of(2026, 9, 1))),
                new OpenInstallmentView(receivableId, installment("20.00", LocalDate.of(2026, 10, 1)))
        );

        ReceivablePosition position = ReceivablePosition.calcular(parcelas, DATA_BASE, null);

        assertThat(position.quantidadeTitulosEmAberto()).isEqualTo(1);
    }

    @Test
    void shouldUseTodayWhenDataBaseIsNull() {
        ReceivablePosition position = ReceivablePosition.calcular(List.of(), null, null);

        assertThat(position.dataBase()).isEqualTo(LocalDate.now());
    }

    @Test
    void shouldEchoClienteIdInResult() {
        UUID clienteId = UUID.randomUUID();

        ReceivablePosition position = ReceivablePosition.calcular(List.of(), DATA_BASE, clienteId);

        assertThat(position.clienteId()).isEqualTo(clienteId);
    }

    private static Installment installment(String valor, LocalDate dataVencimento) {
        return Installment.of(
                UUID.randomUUID(),
                1,
                new BigDecimal(valor),
                dataVencimento,
                BigDecimal.ZERO,
                SituacaoParcela.EM_ABERTO
        );
    }
}
