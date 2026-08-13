package com.example.demo.application.service;

import com.example.demo.domain.exception.CustomerNotFoundException;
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

class GetCustomerServiceTest {

    private final InMemoryCustomerRepository repository = new InMemoryCustomerRepository();
    private final GetCustomerService service = new GetCustomerService(repository);

    @Test
    void shouldReturnCustomerById() {
        Customer customer = Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", null);
        repository.save(customer);

        Customer found = service.execute(customer.id());

        assertThat(found.id()).isEqualTo(customer.id());
    }

    @Test
    void shouldRejectMissingCustomer() {
        assertThatThrownBy(() -> service.execute(UUID.randomUUID()))
                .isInstanceOf(CustomerNotFoundException.class);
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
            return data.stream().filter(customer -> customer.id().equals(id)).findFirst();
        }

        @Override
        public boolean existsByDocumento(String documento) {
            return false;
        }

        @Override
        public List<Customer> search(CustomerSearchFilter filter) {
            return List.copyOf(data);
        }
    }
}
