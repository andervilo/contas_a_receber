package com.example.demo.application.service;

import com.example.demo.application.ports.in.GetCustomerUseCase;
import com.example.demo.domain.exception.CustomerNotFoundException;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.ports.out.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetCustomerService implements GetCustomerUseCase {

    private final CustomerRepository customerRepository;

    public GetCustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer execute(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
