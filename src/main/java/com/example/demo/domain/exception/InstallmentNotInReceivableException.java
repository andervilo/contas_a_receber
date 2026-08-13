package com.example.demo.domain.exception;

import java.util.UUID;

public class InstallmentNotInReceivableException extends DomainException {

    public InstallmentNotInReceivableException(UUID receivableId, UUID installmentId) {
        super("parcela " + installmentId + " não pertence ao título " + receivableId);
    }
}
