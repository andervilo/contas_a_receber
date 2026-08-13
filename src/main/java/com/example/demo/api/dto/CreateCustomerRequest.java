package com.example.demo.api.dto;

import com.example.demo.application.ports.in.CreateCustomerCommand;
import com.example.demo.domain.model.TipoPessoa;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro de um cliente")
public record CreateCustomerRequest(
        @Schema(description = "Tipo de pessoa", example = "FISICA") TipoPessoa tipoPessoa,
        @Schema(description = "CPF ou CNPJ (somente números)", example = "12345678901") String documento,
        @Schema(description = "Nome ou razão social", example = "João da Silva") String nome,
        @Schema(description = "E-mail de contato", example = "joao@example.com") String email
) {
    public CreateCustomerCommand toCommand() {
        return new CreateCustomerCommand(tipoPessoa, documento, nome, email);
    }
}
