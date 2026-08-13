package com.example.demo.api;

import com.example.demo.api.dto.CreateCustomerRequest;
import com.example.demo.api.dto.CustomerResponse;
import com.example.demo.application.ports.in.CreateCustomerUseCase;
import com.example.demo.application.ports.in.GetCustomerUseCase;
import com.example.demo.application.ports.in.SearchCustomersUseCase;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;
import com.example.demo.domain.model.TipoPessoa;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerControllerTest {

    @Test
    void shouldCreateCustomerAndMapResponse() {
        Customer customer = Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", "maria@exemplo.com");
        CreateCustomerUseCase createUseCase = command -> customer;
        GetCustomerUseCase getUseCase = id -> customer;
        SearchCustomersUseCase searchUseCase = filter -> List.of(customer);
        CustomerController controller = new CustomerController(createUseCase, getUseCase, searchUseCase);

        CustomerResponse response = controller.create(
                new CreateCustomerRequest(TipoPessoa.PF, "39053344705", "Maria Silva", "maria@exemplo.com"));

        assertThat(response.id()).isEqualTo(customer.id());
        assertThat(response.tipoPessoa()).isEqualTo(TipoPessoa.PF);
        assertThat(response.documento()).isEqualTo("39053344705");
        assertThat(response.ativo()).isTrue();
    }

    @Test
    void shouldReturnCustomerById() {
        Customer customer = Customer.novo(TipoPessoa.PJ, "11222333000181", "Empresa X", null);
        CustomerController controller = new CustomerController(
                command -> customer,
                id -> customer,
                filter -> List.of(customer));

        CustomerResponse response = controller.getById(UUID.randomUUID());

        assertThat(response.tipoPessoa()).isEqualTo(TipoPessoa.PJ);
        assertThat(response.documento()).isEqualTo("11222333000181");
    }

    @Test
    void shouldSearchCustomers() {
        Customer customer = Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", null);
        CustomerController controller = new CustomerController(
                command -> customer,
                id -> customer,
                filter -> List.of(customer));

        List<CustomerResponse> responses = controller.search(null, null);

        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst().documento()).isEqualTo("39053344705");
    }

    @Test
    void shouldPassSearchFiltersToUseCase() {
        Customer customer = Customer.novo(TipoPessoa.PF, "39053344705", "Maria Silva", null);
        final CustomerSearchFilter[] captured = new CustomerSearchFilter[1];
        CustomerController controller = new CustomerController(
                command -> customer,
                id -> customer,
                filter -> {
                    captured[0] = filter;
                    return List.of(customer);
                });

        controller.search("390.533.447-05", TipoPessoa.PF);

        assertThat(captured[0].documento()).isEqualTo("390.533.447-05");
        assertThat(captured[0].tipoPessoa()).isEqualTo(TipoPessoa.PF);
    }
}
