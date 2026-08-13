package com.example.demo.application.service;

import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;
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

class GetReceivableServiceTest {

    private final InMemoryReceivableRepository repository = new InMemoryReceivableRepository();
    private final GetReceivableService service = new GetReceivableService(repository);

    @Test
    void shouldReturnReceivableById() {
        Receivable receivable = sampleReceivable();
        repository.save(receivable);

        Receivable found = service.execute(receivable.id());

        assertThat(found.id()).isEqualTo(receivable.id());
    }

    @Test
    void shouldRejectMissingReceivable() {
        assertThatThrownBy(() -> service.execute(UUID.randomUUID()))
                .isInstanceOf(ReceivableNotFoundException.class);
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
}
