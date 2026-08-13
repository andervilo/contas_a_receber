package com.example.demo.application.service;

import com.example.demo.application.ports.in.GetReceivableUseCase;
import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetReceivableService implements GetReceivableUseCase {

    private final ReceivableRepository receivableRepository;

    public GetReceivableService(ReceivableRepository receivableRepository) {
        this.receivableRepository = receivableRepository;
    }

    @Override
    public Receivable execute(UUID id) {
        return receivableRepository.findById(id)
                .orElseThrow(() -> new ReceivableNotFoundException(id));
    }
}
