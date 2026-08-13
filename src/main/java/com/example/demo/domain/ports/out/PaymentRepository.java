package com.example.demo.domain.ports.out;

import com.example.demo.domain.model.Payment;

public interface PaymentRepository {

    Payment save(Payment payment);
}
