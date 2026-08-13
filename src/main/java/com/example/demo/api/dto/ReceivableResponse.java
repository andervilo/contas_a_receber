package com.example.demo.api.dto;

import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReceivableResponse(
        UUID id,
        UUID clienteId,
        String numeroDocumento,
        BigDecimal valorTotal,
        LocalDate dataEmissao,
        SituacaoTitulo situacao,
        List<InstallmentResponse> parcelas
) {
    public static ReceivableResponse from(Receivable receivable) {
            return from(receivable, LocalDate.now());
        }

        public static ReceivableResponse from(Receivable receivable, LocalDate dataBase) {
            return new ReceivableResponse(
                    receivable.id(),
                    receivable.clienteId(),
                    receivable.numeroDocumento(),
                    receivable.valorTotal(),
                    receivable.dataEmissao(),
                    receivable.situacaoEm(dataBase),
                    receivable.parcelas().stream()
                            .map(parcela -> InstallmentResponse.from(parcela, dataBase))
                            .toList()
            );
        }

    public record InstallmentResponse(
            UUID id,
            Integer numero,
            BigDecimal valor,
            LocalDate dataVencimento,
            BigDecimal valorRecebido,
            SituacaoParcela situacao
    ) {
        public static InstallmentResponse from(Installment installment, LocalDate dataBase) {
            return new InstallmentResponse(
                    installment.id(),
                    installment.numero(),
                    installment.valor(),
                    installment.dataVencimento(),
                    installment.valorRecebido(),
                    installment.situacaoEm(dataBase)
            );
        }
    }
}
