package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Receivable;

import java.util.UUID;

public interface CancelReceivableUseCase {

    Receivable execute(UUID id);
}
