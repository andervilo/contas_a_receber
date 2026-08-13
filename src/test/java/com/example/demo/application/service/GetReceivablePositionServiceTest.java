package com.example.demo.application.service;

import com.example.demo.application.ports.in.GetCustomerUseCase;
import com.example.demo.domain.exception.CustomerNotFoundException;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.OpenInstallmentView;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivablePosition;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.TipoPessoa;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetReceivablePositionServiceTest {

    @Test
    void shouldUseTodayWhenDataBaseIsAbsent() {
        RecordingReceivableRepository repository = new RecordingReceivableRepository(List.of());
        GetReceivablePositionService service = new GetReceivablePositionService(repository, id -> sampleCustomer());

        ReceivablePosition position = service.execute(null, null);

        assertThat(position.dataBase()).isEqualTo(LocalDate.now());
        assertThat(position.clienteId()).isNull();
    }

    @Test
    void shouldConsolidateAllCustomersWhenClienteIdAbsent() {
        UUID receivableId = UUID.randomUUID();
        RecordingReceivableRepository repository = new RecordingReceivableRepository(List.of(
                new OpenInstallmentView(receivableId, Installment.of(
                        UUID.randomUUID(), 1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 1),
                        BigDecimal.ZERO, SituacaoParcela.EM_ABERTO))
        ));
        GetReceivablePositionService service = new GetReceivablePositionService(repository, id -> sampleCustomer());

        ReceivablePosition position = service.execute(null, LocalDate.of(2026, 9, 30));

        assertThat(repository.clienteIdConsultado.get()).isNull();
        assertThat(position.totalEmAberto()).isEqualByComparingTo("100.00");
    }

    @Test
    void shouldValidateCustomerExistenceWhenClienteIdPresent() {
        UUID clienteId = UUID.randomUUID();
        RecordingReceivableRepository repository = new RecordingReceivableRepository(List.of());
        GetReceivablePositionService service = new GetReceivablePositionService(repository, id -> {
            assertThat(id).isEqualTo(clienteId);
            return sampleCustomer();
        });

        service.execute(clienteId, LocalDate.of(2026, 9, 30));

        assertThat(repository.clienteIdConsultado.get()).isEqualTo(clienteId);
    }

    @Test
    void shouldRejectNonExistingCustomer() {
        UUID clienteId = UUID.randomUUID();
        RecordingReceivableRepository repository = new RecordingReceivableRepository(List.of());
        GetReceivablePositionService service = new GetReceivablePositionService(repository, id -> {
            throw new CustomerNotFoundException(id);
        });

        assertThatThrownBy(() -> service.execute(clienteId, LocalDate.of(2026, 9, 30)))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    private static Customer sampleCustomer() {
        return Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", null);
    }

    private static class RecordingReceivableRepository implements ReceivableRepository {
        private final List<OpenInstallmentView> parcelas;
        private final AtomicReference<UUID> clienteIdConsultado = new AtomicReference<>();

        private RecordingReceivableRepository(List<OpenInstallmentView> parcelas) {
            this.parcelas = parcelas;
        }

        @Override
        public Receivable save(Receivable receivable) {
            return receivable;
        }

        @Override
        public Optional<Receivable> findById(UUID id) {
            return Optional.empty();
        }

        @Override
        public List<Receivable> search(ReceivableSearchFilter filter) {
            return List.of();
        }

        @Override
        public List<OpenInstallmentView> findOpenInstallments(UUID clienteId) {
            clienteIdConsultado.set(clienteId);
            return parcelas;
        }
    }
}
