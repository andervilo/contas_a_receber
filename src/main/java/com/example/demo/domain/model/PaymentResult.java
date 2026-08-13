package com.example.demo.domain.model;

import java.math.BigDecimal;

public record PaymentResult(
        Payment payment,
        Receivable receivable,
        Installment installment,
        BigDecimal saldoParcela
) {
}
