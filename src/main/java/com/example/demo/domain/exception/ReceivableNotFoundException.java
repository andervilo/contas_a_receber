package com.example.demo.domain.exception;

import java.util.UUID;

public class ReceivableNotFoundException extends DomainException {

    public ReceivableNotFoundException(UUID id) {
        super("título não encontrado: " + id);
    }
}
