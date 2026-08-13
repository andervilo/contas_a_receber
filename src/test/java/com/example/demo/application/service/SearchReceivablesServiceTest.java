package com.example.demo.application.service;

import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SearchReceivablesServiceTest {

    private final CapturingReceivableRepository repository = new CapturingReceivableRepository();
    private final SearchReceivablesService service = new SearchReceivablesService(repository);

    @Test
    void shouldDelegateSearchToRepository() {
        ReceivableSearchFilter filter = new ReceivableSearchFilter(UUID.randomUUID(), null, null, null);
        repository.result = List.of();

        List<Receivable> result = service.execute(filter);

        assertThat(result).isEmpty();
        assertThat(repository.lastFilter).isEqualTo(filter);
    }

    private static class CapturingReceivableRepository implements ReceivableRepository {
        private ReceivableSearchFilter lastFilter;
        private List<Receivable> result = List.of();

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
            lastFilter = filter;
            return result;
        }

        @Override
        public List<com.example.demo.domain.model.OpenInstallmentView> findOpenInstallments(UUID clienteId) {
            return List.of();
        }
    }
}
