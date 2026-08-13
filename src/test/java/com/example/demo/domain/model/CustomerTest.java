package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    @Test
    void shouldCreateActiveCustomerWithNormalizedFields() {
        Customer customer = Customer.novo(TipoPessoa.PF, "390.533.447-05", "  Maria Silva  ", "maria@exemplo.com");

        assertThat(customer.id()).isNotNull();
        assertThat(customer.ativo()).isTrue();
        assertThat(customer.documento().value()).isEqualTo("39053344705");
        assertThat(customer.nome()).isEqualTo("Maria Silva");
        assertThat(customer.email()).isEqualTo("maria@exemplo.com");
    }

    @Test
    void shouldAllowNullEmail() {
        Customer customer = Customer.novo(TipoPessoa.PJ, "11222333000181", "Empresa X", null);

        assertThat(customer.email()).isNull();
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> Customer.novo(TipoPessoa.PF, "39053344705", "   ", null))
                .isInstanceOf(InvalidCustomerException.class);
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThatThrownBy(() -> Customer.novo(TipoPessoa.PF, "39053344705", "Maria", "invalido"))
                .isInstanceOf(InvalidCustomerException.class);
    }
}
