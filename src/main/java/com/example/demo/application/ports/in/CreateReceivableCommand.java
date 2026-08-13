package com.example.demo.application.ports.in;

import com.example.demo.domain.model.NovaParcela;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateReceivableCommand(
        UUID clienteId,
        String numeroDocumento,
        LocalDate dataEmissao,
        List<NovaParcela> parcelas
) {
}
