package com.example.demo.domain.ports.out;

import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findById(UUID id);

    boolean existsByDocumento(String documento);

    List<Customer> search(CustomerSearchFilter filter);
}
