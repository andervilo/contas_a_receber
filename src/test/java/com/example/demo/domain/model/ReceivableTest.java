package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.exception.ReceivableNotCancelableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReceivableTest {

    @Test
    void shouldCreateReceivableWithSequentialInstallmentsAndTotal() {
        Receivable receivable = Receivable.novo(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.of(2026, 8, 13),
                List.of(
                        NovaParcela.of(2, new BigDecimal("150.00"), LocalDate.of(2026, 10, 13)),
                        NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13))
                )
        );

        assertThat(receivable.situacao()).isEqualTo(SituacaoTitulo.EM_ABERTO);
        assertThat(receivable.valorTotal()).isEqualByComparingTo("250.00");
        assertThat(receivable.parcelas()).extracting(Installment::numero).containsExactly(1, 2);
    }

    @Test
    void shouldRejectEmptyInstallments() {
        assertThatThrownBy(() -> Receivable.novo(UUID.randomUUID(), "FAT-2026-001", LocalDate.now(), List.of()))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectNullCustomerId() {
        assertThatThrownBy(() -> Receivable.novo(null, "FAT-2026-001", LocalDate.now(),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.now().plusDays(30)))))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectBlankNumeroDocumento() {
        assertThatThrownBy(() -> Receivable.novo(UUID.randomUUID(), "   ", LocalDate.now(),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.now().plusDays(30)))))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectNullDataEmissao() {
        assertThatThrownBy(() -> Receivable.novo(UUID.randomUUID(), "FAT-2026-001", null,
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.now().plusDays(30)))))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectDuplicatedInstallmentNumbers() {
        assertThatThrownBy(() -> Receivable.novo(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.now(),
                List.of(
                        NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.now().plusDays(30)),
                        NovaParcela.of(1, new BigDecimal("150.00"), LocalDate.now().plusDays(60))
                )))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectGappedInstallmentNumbers() {
        assertThatThrownBy(() -> Receivable.novo(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.now(),
                List.of(
                        NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.now().plusDays(30)),
                        NovaParcela.of(3, new BigDecimal("150.00"), LocalDate.now().plusDays(60))
                )))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldCancelReceivableWithoutReceipts() {
        Receivable receivable = Receivable.novo(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.of(2026, 8, 13),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
        );

        Receivable canceled = receivable.cancelar();

        assertThat(canceled.situacao()).isEqualTo(SituacaoTitulo.CANCELADO);
    }

    @Test
    void shouldRejectCancelingAlreadyCanceledReceivable() {
        Receivable receivable = Receivable.novo(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.of(2026, 8, 13),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
        ).cancelar();

        assertThatThrownBy(receivable::cancelar)
                .isInstanceOf(ReceivableNotCancelableException.class);
    }

    @Test
    void shouldRejectCancelingReceivableWithPayments() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.of(2026, 9, 13),
                        new BigDecimal("20.00"),
                        SituacaoParcela.PARCIALMENTE_RECEBIDO))
        );

        assertThatThrownBy(receivable::cancelar)
                .isInstanceOf(ReceivableNotCancelableException.class);
    }

    @Test
    void shouldRegisterPartialPaymentAndUpdateStates() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.of(2026, 9, 13),
                        BigDecimal.ZERO,
                        SituacaoParcela.EM_ABERTO))
        );

        PaymentResult result = receivable.registrarRecebimento(
                receivable.parcelas().getFirst().id(),
                new BigDecimal("40.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX
        );

        assertThat(result.payment().valor()).isEqualByComparingTo("40.00");
        assertThat(result.installment().valorRecebido()).isEqualByComparingTo("40.00");
        assertThat(result.installment().situacao()).isEqualTo(SituacaoParcela.PARCIALMENTE_RECEBIDO);
        assertThat(result.receivable().situacao()).isEqualTo(SituacaoTitulo.PARCIALMENTE_RECEBIDO);
    }

    @Test
    void shouldRegisterFullPaymentAndCloseTitle() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
                        .stream()
                        .map(Installment::nova)
                        .toList()
        );

        PaymentResult result = receivable.registrarRecebimento(
                receivable.parcelas().getFirst().id(),
                new BigDecimal("100.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX
        );

        assertThat(result.installment().situacao()).isEqualTo(SituacaoParcela.RECEBIDO);
        assertThat(result.receivable().situacao()).isEqualTo(SituacaoTitulo.RECEBIDO);
        assertThat(result.saldoParcela()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRejectPaymentExceedingBalance() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.of(2026, 9, 13),
                        BigDecimal.ZERO,
                        SituacaoParcela.EM_ABERTO))
        );

        assertThatThrownBy(() -> receivable.registrarRecebimento(
                receivable.parcelas().getFirst().id(),
                new BigDecimal("120.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX))
                .isInstanceOf(com.example.demo.domain.exception.PaymentExceedsBalanceException.class);
    }

    @Test
    void shouldRejectPaymentForClosedTitle() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.RECEBIDO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.of(2026, 9, 13),
                        new BigDecimal("100.00"),
                        SituacaoParcela.RECEBIDO))
        );

        assertThatThrownBy(() -> receivable.registrarRecebimento(
                receivable.parcelas().getFirst().id(),
                new BigDecimal("10.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX))
                .isInstanceOf(com.example.demo.domain.exception.ReceivableNotReceivableException.class);
    }

    @Test
    void shouldDeriveOverdueInstallmentOnRead() {
        Installment installment = Installment.of(
                UUID.randomUUID(),
                1,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 9, 13),
                BigDecimal.ZERO,
                SituacaoParcela.EM_ABERTO
        );

        assertThat(installment.situacaoEm(LocalDate.of(2026, 9, 14))).isEqualTo(SituacaoParcela.VENCIDO);
    }
}
