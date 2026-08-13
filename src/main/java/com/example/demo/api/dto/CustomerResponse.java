package com.example.demo.api.dto;

import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.TipoPessoa;

import java.util.UUID;

public record CustomerResponse(
        UUID id,
        TipoPessoa tipoPessoa,
        String documento,
        String nome,
        String email,
        boolean ativo
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.tipoPessoa(),
                customer.documento().value(),
                customer.nome(),
                customer.email(),
                customer.ativo()
        );
    }
}
