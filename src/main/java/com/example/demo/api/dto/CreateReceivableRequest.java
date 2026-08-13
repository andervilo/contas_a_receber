package com.example.demo.api.dto;

import com.example.demo.application.ports.in.CreateReceivableCommand;
import com.example.demo.domain.model.NovaParcela;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "Dados para criação de um título a receber")
public record CreateReceivableRequest(
        @Schema(description = "Identificador do cliente") UUID clienteId,
        @Schema(description = "Número do documento", example = "NF-1001") String numeroDocumento,
        @Schema(description = "Data de emissão do título") LocalDate dataEmissao,
        @Schema(description = "Lista de parcelas do título") List<InstallmentRequest> parcelas
) {
    public CreateReceivableCommand toCommand() {
        return new CreateReceivableCommand(
                clienteId,
                numeroDocumento,
                dataEmissao,
                parcelas == null ? List.of() : parcelas.stream()
                        .map(InstallmentRequest::toDomain)
                        .toList()
        );
    }

    @Schema(description = "Dados de uma parcela do título")
    public record InstallmentRequest(
            @Schema(description = "Número sequencial da parcela", example = "1") Integer numero,
            @Schema(description = "Valor da parcela", example = "100.00") BigDecimal valor,
            @Schema(description = "Data de vencimento da parcela") LocalDate dataVencimento) {
        public NovaParcela toDomain() {
            return NovaParcela.of(numero, valor, dataVencimento);
        }
    }
}
