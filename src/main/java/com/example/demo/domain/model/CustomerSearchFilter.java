package com.example.demo.domain.model;

/**
 * Filtro opcional para busca de clientes. Campos nulos são ignorados.
 */
public record CustomerSearchFilter(String documento, TipoPessoa tipoPessoa) {
}
