package com.example.demo.application.service;

import com.example.demo.application.ports.in.SearchCustomersUseCase;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;
import com.example.demo.domain.ports.out.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchCustomersService implements SearchCustomersUseCase {

    private final CustomerRepository customerRepository;

    public SearchCustomersService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public List<Customer> execute(CustomerSearchFilter filter) {
        return customerRepository.search(filter);
    }
}
