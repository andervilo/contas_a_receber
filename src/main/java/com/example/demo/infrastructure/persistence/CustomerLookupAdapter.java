package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.ports.out.CustomerLookup;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerLookupAdapter implements CustomerLookup {

    private final CustomerJpaRepository customerJpaRepository;

    public CustomerLookupAdapter(CustomerJpaRepository customerJpaRepository) {
        this.customerJpaRepository = customerJpaRepository;
    }

    @Override
    public boolean existsActive(UUID clienteId) {
        if (clienteId == null) {
            return false;
        }
        return customerJpaRepository.existsByIdAndAtivoTrue(clienteId);
    }
}
