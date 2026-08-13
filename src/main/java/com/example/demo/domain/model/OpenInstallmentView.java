package com.example.demo.domain.model;

import java.util.UUID;

/**
 * Projeção de leitura de uma parcela com saldo em aberto, junto do título ao qual pertence.
 * Usada para agregações (posição de contas a receber) sem expor a entidade de persistência.
 */
public record OpenInstallmentView(UUID receivableId, Installment installment) {
}
