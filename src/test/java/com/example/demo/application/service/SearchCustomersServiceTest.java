package com.example.demo.application.service;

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

class SearchCustomersServiceTest {

    private final CapturingCustomerRepository repository = new CapturingCustomerRepository();
    private final SearchCustomersService service = new SearchCustomersService(repository);

    @Test
    void shouldDelegateSearchToRepository() {
        CustomerSearchFilter filter = new CustomerSearchFilter("39053344705", TipoPessoa.PF);
        repository.result = List.of(Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", null));

        List<Customer> customers = service.execute(filter);

        assertThat(customers).hasSize(1);
        assertThat(repository.lastFilter).isEqualTo(filter);
    }

    private static class CapturingCustomerRepository implements CustomerRepository {
        private CustomerSearchFilter lastFilter;
        private List<Customer> result = List.of();

        @Override
        public Customer save(Customer customer) {
            return customer;
        }

        @Override
        public Optional<Customer> findById(UUID id) {
            return Optional.empty();
        }

        @Override
        public boolean existsByDocumento(String documento) {
            return false;
        }

        @Override
        public List<Customer> search(CustomerSearchFilter filter) {
            lastFilter = filter;
            return result;
        }
    }
}
