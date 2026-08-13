package com.example.demo.api.dto;

import com.example.demo.domain.model.FormaRecebimento;
import com.example.demo.domain.model.PaymentResult;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentResponse(
        UUID recebimentoId,
        UUID tituloId,
        UUID parcelaId,
        BigDecimal valor,
        LocalDate dataRecebimento,
        FormaRecebimento formaRecebimento,
        SituacaoParcela parcelaSituacao,
        SituacaoTitulo tituloSituacao,
        BigDecimal saldoParcela
) {
    public static PaymentResponse from(PaymentResult result) {
        return new PaymentResponse(
                result.payment().id(),
                result.receivable().id(),
                result.installment().id(),
                result.payment().valor(),
                result.payment().dataRecebimento(),
                result.payment().formaRecebimento(),
                result.installment().situacao(),
                result.receivable().situacao(),
                result.saldoParcela()
        );
    }
}
