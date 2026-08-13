package com.example.demo.api;

import com.example.demo.api.dto.PaymentResponse;
import com.example.demo.api.dto.RegisterPaymentRequest;
import com.example.demo.application.ports.in.RegisterPaymentCommand;
import com.example.demo.application.ports.in.RegisterPaymentUseCase;
import com.example.demo.domain.model.FormaRecebimento;
import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.Payment;
import com.example.demo.domain.model.PaymentResult;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentControllerTest {

    @Test
    void shouldRegisterPaymentAndMapResponse() {
        PaymentResult result = sampleResult();
        RegisterPaymentUseCase useCase = command -> result;
        PaymentController controller = new PaymentController(useCase);

        PaymentResponse response = controller.register(
                result.receivable().id(),
                result.installment().id(),
                new RegisterPaymentRequest(new BigDecimal("40.00"), LocalDate.of(2026, 9, 10), FormaRecebimento.PIX)
        );

        assertThat(response.recebimentoId()).isEqualTo(result.payment().id());
        assertThat(response.tituloId()).isEqualTo(result.receivable().id());
        assertThat(response.parcelaSituacao()).isEqualTo(SituacaoParcela.PARCIALMENTE_RECEBIDO);
    }

    private static PaymentResult sampleResult() {
        UUID tituloId = UUID.randomUUID();
        UUID parcelaId = UUID.randomUUID();
        Payment payment = new Payment(UUID.randomUUID(), parcelaId, new BigDecimal("40.00"), LocalDate.of(2026, 9, 10), FormaRecebimento.PIX);
        Installment installment = Installment.of(
                parcelaId,
                1,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 9, 13),
                new BigDecimal("40.00"),
                SituacaoParcela.PARCIALMENTE_RECEBIDO
        );
        Receivable receivable = Receivable.of(
                tituloId,
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.PARCIALMENTE_RECEBIDO,
                List.of(installment)
        );
        return new PaymentResult(payment, receivable, installment, new BigDecimal("60.00"));
    }
}
