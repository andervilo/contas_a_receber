package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidReceivableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NovaParcelaTest {

    @Test
    void shouldRejectInvalidNumero() {
        assertThatThrownBy(() -> NovaParcela.of(0, new BigDecimal("100.00"), LocalDate.now()))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectInvalidValor() {
        assertThatThrownBy(() -> NovaParcela.of(1, BigDecimal.ZERO, LocalDate.now()))
                .isInstanceOf(InvalidReceivableException.class);
    }

    @Test
    void shouldRejectNullDueDate() {
        assertThatThrownBy(() -> NovaParcela.of(1, new BigDecimal("100.00"), null))
                .isInstanceOf(InvalidReceivableException.class);
    }
}
