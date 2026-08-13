package com.example.demo.domain.exception;

import java.math.BigDecimal;

public class PaymentExceedsBalanceException extends DomainException {

    public PaymentExceedsBalanceException(BigDecimal valor, BigDecimal saldo) {
        super("valor do recebimento " + valor + " excede o saldo da parcela " + saldo);
    }
}
