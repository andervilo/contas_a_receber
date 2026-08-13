package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Receivable;

public interface CreateReceivableUseCase {

    Receivable execute(CreateReceivableCommand command);
}
