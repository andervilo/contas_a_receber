package com.example.demo.domain.exception;

import java.util.UUID;

public class ReceivableNotCancelableException extends DomainException {

    public ReceivableNotCancelableException(UUID id) {
        super("título não pode ser cancelado: " + id);
    }
}
