package com.example.demo.domain.ports.out;

import com.example.demo.domain.model.OpenInstallmentView;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceivableRepository {

    Receivable save(Receivable receivable);

    Optional<Receivable> findById(UUID id);

    List<Receivable> search(ReceivableSearchFilter filter);

    /**
     * Parcelas com saldo > 0 pertencentes a títulos não cancelados, opcionalmente filtradas por cliente.
     * Usada pela posição de contas a receber (Fase 4).
     */
    List<OpenInstallmentView> findOpenInstallments(UUID clienteId);
}
