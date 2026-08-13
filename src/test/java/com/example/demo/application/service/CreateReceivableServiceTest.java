package com.example.demo.application.service;

import com.example.demo.application.ports.in.CreateReceivableCommand;
import com.example.demo.domain.exception.CustomerNotActiveException;
import com.example.demo.domain.model.NovaParcela;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoTitulo;
import com.example.demo.domain.ports.out.CustomerLookup;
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

class CreateReceivableServiceTest {

    private final InMemoryReceivableRepository receivableRepository = new InMemoryReceivableRepository();
    private final CustomerLookup customerLookup = clienteId -> true;
    private final CreateReceivableService service = new CreateReceivableService(receivableRepository, customerLookup);

    @Test
    void shouldCreateAndPersistReceivable() {
        CreateReceivableCommand command = new CreateReceivableCommand(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.of(2026, 8, 13),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
        );

        Receivable created = service.execute(command);

        assertThat(created.situacao()).isEqualTo(SituacaoTitulo.EM_ABERTO);
        assertThat(created.valorTotal()).isEqualByComparingTo("100.00");
        assertThat(receivableRepository.findById(created.id())).isPresent();
    }

    @Test
    void shouldRejectInactiveCustomer() {
        CreateReceivableService inactiveService = new CreateReceivableService(receivableRepository, clienteId -> false);
        CreateReceivableCommand command = new CreateReceivableCommand(
                UUID.randomUUID(),
                "FAT-2026-001",
                LocalDate.of(2026, 8, 13),
                List.of(NovaParcela.of(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
        );

        assertThatThrownBy(() -> inactiveService.execute(command))
                .isInstanceOf(CustomerNotActiveException.class);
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
}
