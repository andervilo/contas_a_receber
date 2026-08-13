package com.example.demo.application.service;

import com.example.demo.application.ports.in.SearchReceivablesUseCase;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchReceivablesService implements SearchReceivablesUseCase {

    private final ReceivableRepository receivableRepository;

    public SearchReceivablesService(ReceivableRepository receivableRepository) {
        this.receivableRepository = receivableRepository;
    }

    @Override
    public List<Receivable> execute(ReceivableSearchFilter filter) {
        return receivableRepository.search(filter);
    }
}
