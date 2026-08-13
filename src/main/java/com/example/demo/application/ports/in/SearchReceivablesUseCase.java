package com.example.demo.application.ports.in;

import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;

import java.util.List;

public interface SearchReceivablesUseCase {

    List<Receivable> execute(ReceivableSearchFilter filter);
}
