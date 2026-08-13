package com.example.demo.domain.exception;

import java.util.UUID;

public class CustomerNotFoundException extends DomainException {

    public CustomerNotFoundException(UUID id) {
        super("cliente não encontrado: " + id);
    }
}
