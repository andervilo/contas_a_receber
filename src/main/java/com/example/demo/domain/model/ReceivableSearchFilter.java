package com.example.demo.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record ReceivableSearchFilter(
        UUID clienteId,
        SituacaoTitulo situacao,
        LocalDate vencimentoInicio,
        LocalDate vencimentoFim
) {
}
