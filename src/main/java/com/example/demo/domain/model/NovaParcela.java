package com.example.demo.domain.model;

import com.example.demo.domain.exception.InvalidReceivableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record NovaParcela(Integer numero, BigDecimal valor, LocalDate dataVencimento) {

    public static NovaParcela of(Integer numero, BigDecimal valor, LocalDate dataVencimento) {
        if (numero == null || numero <= 0) {
            throw new InvalidReceivableException("numero da parcela deve iniciar em 1");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new InvalidReceivableException("valor da parcela deve ser maior que zero");
        }
        if (dataVencimento == null) {
            throw new InvalidReceivableException("data de vencimento da parcela é obrigatória");
        }
        return new NovaParcela(numero, valor.setScale(2, RoundingMode.HALF_UP), dataVencimento);
    }
}
