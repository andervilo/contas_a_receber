package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;

import java.util.List;

public interface SearchCustomersUseCase {
    List<Customer> execute(CustomerSearchFilter filter);
}
