package com.example.demo.application.service;

import com.example.demo.application.ports.in.CancelReceivableUseCase;
import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CancelReceivableService implements CancelReceivableUseCase {

    private final ReceivableRepository receivableRepository;

    public CancelReceivableService(ReceivableRepository receivableRepository) {
        this.receivableRepository = receivableRepository;
    }

    @Transactional
    @Override
    public Receivable execute(UUID id) {
        Receivable receivable = receivableRepository.findById(id)
                .orElseThrow(() -> new ReceivableNotFoundException(id));
        Receivable canceled = receivable.cancelar();
        return receivableRepository.save(canceled);
    }
}
