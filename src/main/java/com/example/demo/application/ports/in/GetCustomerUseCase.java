package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Customer;

import java.util.UUID;

public interface GetCustomerUseCase {
    Customer execute(UUID id);
}
