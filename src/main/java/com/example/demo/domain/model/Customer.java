package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidCustomerException;

import java.util.UUID;
import java.util.regex.Pattern;

public record Customer(
        UUID id,
        TipoPessoa tipoPessoa,
        Document documento,
        String nome,
        String email,
        boolean ativo
) {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Cria um novo cliente já validado e ativo.
     */
    public static Customer novo(TipoPessoa tipoPessoa, String documento, String nome, String email) {
        Document doc = Document.of(tipoPessoa, documento);
        String nomeNormalizado = nome == null ? "" : nome.trim();
        if (nomeNormalizado.isEmpty()) {
            throw new InvalidCustomerException("nome é obrigatório");
        }
        String emailNormalizado = (email == null || email.isBlank()) ? null : email.trim();
        if (emailNormalizado != null && !EMAIL.matcher(emailNormalizado).matches()) {
            throw new InvalidCustomerException("email inválido");
        }
        return new Customer(UUID.randomUUID(), tipoPessoa, doc, nomeNormalizado, emailNormalizado, true);
    }

    /**
     * Reconstrói um cliente já existente (ex.: leitura da persistência), sem revalidar o documento.
     */
    public static Customer of(UUID id, TipoPessoa tipoPessoa, String documento, String nome, String email, boolean ativo) {
        return new Customer(id, tipoPessoa, new Document(documento), nome, email, ativo);
    }
}
