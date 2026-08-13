package com.example.demo.domain.exception;

public class InvalidCustomerException extends DomainException {

    public InvalidCustomerException(String message) {
        super(message);
    }
}
