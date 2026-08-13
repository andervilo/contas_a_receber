package com.example.demo.domain.exception;

public class DuplicateDocumentException extends DomainException {

    public DuplicateDocumentException(String documento) {
        super("já existe cliente com o documento " + documento);
    }
}
