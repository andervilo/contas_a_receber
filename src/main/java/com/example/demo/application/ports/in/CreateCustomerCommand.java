package com.example.demo.application.ports.in;

import com.example.demo.domain.model.TipoPessoa;

public record CreateCustomerCommand(TipoPessoa tipoPessoa, String documento, String nome, String email) {
}
