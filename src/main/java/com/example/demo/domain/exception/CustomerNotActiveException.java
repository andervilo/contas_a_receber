package com.example.demo.domain.exception;

import java.util.UUID;

public class CustomerNotActiveException extends DomainException {

    public CustomerNotActiveException(UUID clienteId) {
        super("cliente inativo ou inexistente: " + clienteId);
    }
}
