package com.example.demo.domain.exception;

/**
 * Exceção base do domínio. O tratamento HTTP é responsabilidade da camada de API.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
