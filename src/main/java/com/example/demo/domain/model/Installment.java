package com.example.demo.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public record Installment(
        UUID id,
        Integer numero,
        BigDecimal valor,
        LocalDate dataVencimento,
        BigDecimal valorRecebido,
        SituacaoParcela situacao
) {

    public static Installment nova(NovaParcela parcela) {
        return new Installment(
                UUID.randomUUID(),
                parcela.numero(),
                parcela.valor().setScale(2, RoundingMode.HALF_UP),
                parcela.dataVencimento(),
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                SituacaoParcela.EM_ABERTO
        );
    }

    public static Installment of(UUID id,
                                 Integer numero,
                                 BigDecimal valor,
                                 LocalDate dataVencimento,
                                 BigDecimal valorRecebido,
                                 SituacaoParcela situacao) {
        return new Installment(
                id,
                numero,
                normalize(valor),
                dataVencimento,
                normalize(valorRecebido),
                situacao
        );
    }

    public BigDecimal saldo() {
        return normalize(valor).subtract(normalize(valorRecebido));
    }

    public boolean possuiSaldo() {
        return saldo().compareTo(BigDecimal.ZERO) > 0;
    }

    public SituacaoParcela situacaoEm(LocalDate dataBase) {
        if (dataBase != null && possuiSaldo() && dataVencimento.isBefore(dataBase)) {
            return SituacaoParcela.VENCIDO;
        }
        return situacao;
    }

    public Installment registrarRecebimento(BigDecimal valorRecebidoNovo) {
        BigDecimal valorNormalizado = normalize(valorRecebidoNovo);
        BigDecimal novoValorRecebido = normalize(valorRecebido).add(valorNormalizado).setScale(2, RoundingMode.HALF_UP);
        SituacaoParcela novaSituacao = novoValorRecebido.compareTo(valor) == 0
                ? SituacaoParcela.RECEBIDO
                : SituacaoParcela.PARCIALMENTE_RECEBIDO;
        if (novoValorRecebido.compareTo(valor) > 0) {
            throw new IllegalStateException("recebimento excede o valor da parcela");
        }
        if (valorNormalizado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("recebimento deve ser maior que zero");
        }
        return new Installment(id, numero, valor, dataVencimento, novoValorRecebido, novaSituacao);
    }

    private static BigDecimal normalize(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }
}
