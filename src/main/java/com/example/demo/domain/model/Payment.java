package com.example.demo.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID parcelaId,
        BigDecimal valor,
        LocalDate dataRecebimento,
        FormaRecebimento formaRecebimento
) {

    public static Payment novo(UUID parcelaId, BigDecimal valor, LocalDate dataRecebimento, FormaRecebimento formaRecebimento) {
        return new Payment(
                UUID.randomUUID(),
                parcelaId,
                normalize(valor),
                dataRecebimento,
                formaRecebimento
        );
    }

    private static BigDecimal normalize(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }
}
