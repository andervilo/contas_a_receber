package com.example.demo.api.dto;

import com.example.demo.domain.model.ReceivablePosition;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReceivablePositionResponse(
        LocalDate dataBase,
        UUID clienteId,
        BigDecimal totalEmAberto,
        BigDecimal totalVencido,
        BigDecimal totalAVencer,
        long quantidadeTitulosEmAberto,
        long quantidadeParcelasVencidas
) {
    public static ReceivablePositionResponse from(ReceivablePosition position) {
        return new ReceivablePositionResponse(
                position.dataBase(),
                position.clienteId(),
                position.totalEmAberto(),
                position.totalVencido(),
                position.totalAVencer(),
                position.quantidadeTitulosEmAberto(),
                position.quantidadeParcelasVencidas()
        );
    }
}
