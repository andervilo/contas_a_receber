package com.example.demo.application.service;

import com.example.demo.application.ports.in.CreateCustomerCommand;
import com.example.demo.domain.exception.DuplicateDocumentException;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;
import com.example.demo.domain.model.TipoPessoa;
import com.example.demo.domain.ports.out.CustomerRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateCustomerServiceTest {

    private final InMemoryCustomerRepository repository = new InMemoryCustomerRepository();
    private final CreateCustomerService service = new CreateCustomerService(repository);

    @Test
    void shouldCreateAndPersistActiveCustomer() {
        CreateCustomerCommand command =
                new CreateCustomerCommand(TipoPessoa.PF, "390.533.447-05", "Maria Silva", "maria@exemplo.com");

        Customer created = service.execute(command);

        assertThat(created.ativo()).isTrue();
        assertThat(created.documento().value()).isEqualTo("39053344705");
        assertThat(repository.findById(created.id())).isPresent();
    }

    @Test
    void shouldRejectDuplicateDocument() {
        CreateCustomerCommand command =
                new CreateCustomerCommand(TipoPessoa.PF, "39053344705", "Maria Silva", null);
        service.execute(command);

        assertThatThrownBy(() -> service.execute(command))
                .isInstanceOf(DuplicateDocumentException.class);
    }

    private static class InMemoryCustomerRepository implements CustomerRepository {
        private final List<Customer> data = new ArrayList<>();

        @Override
        public Customer save(Customer customer) {
            data.add(customer);
            return customer;
        }

        @Override
        public Optional<Customer> findById(UUID id) {
            return data.stream().filter(c -> c.id().equals(id)).findFirst();
        }

        @Override
        public boolean existsByDocumento(String documento) {
            return data.stream().anyMatch(c -> c.documento().value().equals(documento));
        }

        @Override
        public List<Customer> search(CustomerSearchFilter filter) {
            return List.copyOf(data);
        }
    }
}
