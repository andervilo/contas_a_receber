package com.example.demo.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentTest {

    @Test
    void shouldCreateNormalizedPayment() {
        Payment payment = Payment.novo(
                UUID.randomUUID(),
                new BigDecimal("40"),
                LocalDate.of(2026, 9, 10),
                FormaRecebimento.PIX
        );

        assertThat(payment.id()).isNotNull();
        assertThat(payment.valor()).isEqualByComparingTo("40.00");
    }
}
