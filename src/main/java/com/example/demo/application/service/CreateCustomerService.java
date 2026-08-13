package com.example.demo.application.service;

import com.example.demo.application.ports.in.CreateCustomerCommand;
import com.example.demo.application.ports.in.CreateCustomerUseCase;
import com.example.demo.domain.exception.DuplicateDocumentException;
import com.example.demo.domain.model.Customer;
import com.example.demo.domain.ports.out.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateCustomerService implements CreateCustomerUseCase {

    private final CustomerRepository customerRepository;

    public CreateCustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer execute(CreateCustomerCommand command) {
        Customer customer = Customer.novo(
                command.tipoPessoa(),
                command.documento(),
                command.nome(),
                command.email()
        );
        if (customerRepository.existsByDocumento(customer.documento().value())) {
            throw new DuplicateDocumentException(customer.documento().value());
        }
        return customerRepository.save(customer);
    }
}
