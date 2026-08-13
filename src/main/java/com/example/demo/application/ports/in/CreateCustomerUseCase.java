package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Customer;

public interface CreateCustomerUseCase {
    Customer execute(CreateCustomerCommand command);
}
