package com.example.demo.application.ports.in;

import com.example.demo.domain.model.FormaRecebimento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RegisterPaymentCommand(
        UUID tituloId,
        UUID parcelaId,
        BigDecimal valor,
        LocalDate dataRecebimento,
        FormaRecebimento formaRecebimento
) {
}
