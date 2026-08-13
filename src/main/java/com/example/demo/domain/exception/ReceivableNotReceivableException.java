package com.example.demo.domain.exception;

import java.util.UUID;

public class ReceivableNotReceivableException extends DomainException {

    public ReceivableNotReceivableException(UUID id) {
        super("título não recebível: " + id);
    }
}
