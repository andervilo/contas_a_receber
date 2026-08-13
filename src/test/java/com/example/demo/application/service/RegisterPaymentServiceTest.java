package com.example.demo.application.service;

import com.example.demo.application.ports.in.RegisterPaymentCommand;
import com.example.demo.domain.exception.InstallmentNotInReceivableException;
import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.model.FormaRecebimento;
import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.Payment;
import com.example.demo.domain.model.PaymentResult;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;
import com.example.demo.domain.ports.out.PaymentRepository;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegisterPaymentServiceTest {

    private final InMemoryReceivableRepository receivableRepository = new InMemoryReceivableRepository();
    private final InMemoryPaymentRepository paymentRepository = new InMemoryPaymentRepository();
    private final RegisterPaymentService service = new RegisterPaymentService(receivableRepository, paymentRepository);

    @Test
    void shouldRegisterPaymentAndPersistBothAggregates() {
        Receivable receivable = sampleReceivable();
        receivableRepository.save(receivable);

        PaymentResult result = service.execute(new RegisterPaymentCommand(
                receivable.id(),
                receivable.parcelas().getFirst().id(),
                new BigDecimal("40.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX
        ));

        assertThat(result.installment().valorRecebido()).isEqualByComparingTo("40.00");
        assertThat(paymentRepository.savedPayment).isNotNull();
        assertThat(receivableRepository.findById(receivable.id())).isPresent();
    }

    @Test
    void shouldRejectMissingReceivable() {
        assertThatThrownBy(() -> service.execute(new RegisterPaymentCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX)))
                .isInstanceOf(ReceivableNotFoundException.class);
    }

    @Test
    void shouldRejectInstallmentNotBelongingToReceivable() {
        Receivable receivable = sampleReceivable();
        receivableRepository.save(receivable);

        assertThatThrownBy(() -> service.execute(new RegisterPaymentCommand(
                receivable.id(),
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX)))
                .isInstanceOf(InstallmentNotInReceivableException.class);
    }

    private static Receivable sampleReceivable() {
        return Receivable.of(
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
    }

    private static class InMemoryReceivableRepository implements ReceivableRepository {
        private final List<Receivable> data = new ArrayList<>();

        @Override
        public Receivable save(Receivable receivable) {
            data.removeIf(item -> item.id().equals(receivable.id()));
            data.add(receivable);
            return receivable;
        }

        @Override
        public Optional<Receivable> findById(UUID id) {
            return data.stream().filter(receivable -> receivable.id().equals(id)).findFirst();
        }

        @Override
        public List<Receivable> search(ReceivableSearchFilter filter) {
            return List.copyOf(data);
        }

        @Override
        public List<com.example.demo.domain.model.OpenInstallmentView> findOpenInstallments(UUID clienteId) {
            return List.of();
        }
    }

    private static class InMemoryPaymentRepository implements PaymentRepository {
        private Payment savedPayment;

        @Override
        public Payment save(Payment payment) {
            this.savedPayment = payment;
            return payment;
        }
    }
}
