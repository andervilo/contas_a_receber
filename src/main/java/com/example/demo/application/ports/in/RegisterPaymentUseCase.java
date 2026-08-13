package com.example.demo.application.ports.in;

import com.example.demo.domain.model.PaymentResult;

public interface RegisterPaymentUseCase {

    PaymentResult execute(RegisterPaymentCommand command);
}
