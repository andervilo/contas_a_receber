package com.example.demo.application.ports.in;

import com.example.demo.domain.model.ReceivablePosition;

import java.time.LocalDate;
import java.util.UUID;

public interface GetReceivablePositionUseCase {

    ReceivablePosition execute(UUID clienteId, LocalDate dataBase);
}
