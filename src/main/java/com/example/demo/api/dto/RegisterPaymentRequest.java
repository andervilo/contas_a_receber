package com.example.demo.api.dto;

import com.example.demo.application.ports.in.RegisterPaymentCommand;
import com.example.demo.domain.model.FormaRecebimento;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para registro de um recebimento de parcela")
public record RegisterPaymentRequest(
        @Schema(description = "Valor recebido", example = "100.00") BigDecimal valor,
        @Schema(description = "Data do recebimento") LocalDate dataRecebimento,
        @Schema(description = "Forma de recebimento", example = "PIX") FormaRecebimento formaRecebimento
) {
    public RegisterPaymentCommand toCommand(java.util.UUID tituloId, java.util.UUID parcelaId) {
        return new RegisterPaymentCommand(tituloId, parcelaId, valor, dataRecebimento, formaRecebimento);
    }
}
