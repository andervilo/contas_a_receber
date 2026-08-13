package com.example.demo.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Posição consolidada de contas a receber (em aberto, vencido e a vencer) para uma
 * dataBase de referência. Função pura: não usa relógio, recebe a dataBase já resolvida.
 */
public record ReceivablePosition(
        LocalDate dataBase,
        UUID clienteId,
        BigDecimal totalEmAberto,
        BigDecimal totalVencido,
        BigDecimal totalAVencer,
        long quantidadeTitulosEmAberto,
        long quantidadeParcelasVencidas
) {

    public static ReceivablePosition calcular(List<OpenInstallmentView> parcelasEmAberto, LocalDate dataBase, UUID clienteId) {
        LocalDate base = dataBase == null ? LocalDate.now() : dataBase;

        List<OpenInstallmentView> comSaldo = parcelasEmAberto == null
                ? List.of()
                : parcelasEmAberto.stream()
                        .filter(view -> view.installment().possuiSaldo())
                        .toList();

        BigDecimal totalVencido = somaSaldo(comSaldo, view -> view.installment().dataVencimento().isBefore(base));
        BigDecimal totalAVencer = somaSaldo(comSaldo, view -> !view.installment().dataVencimento().isBefore(base));
        BigDecimal totalEmAberto = totalVencido.add(totalAVencer).setScale(2, RoundingMode.HALF_UP);

        long quantidadeParcelasVencidas = comSaldo.stream()
                .filter(view -> view.installment().dataVencimento().isBefore(base))
                .count();

        Set<UUID> titulosEmAberto = comSaldo.stream()
                .map(OpenInstallmentView::receivableId)
                .collect(Collectors.toSet());

        return new ReceivablePosition(
                base,
                clienteId,
                totalEmAberto,
                totalVencido,
                totalAVencer,
                titulosEmAberto.size(),
                quantidadeParcelasVencidas
        );
    }

    private static BigDecimal somaSaldo(List<OpenInstallmentView> parcelas, java.util.function.Predicate<OpenInstallmentView> filtro) {
        return parcelas.stream()
                .filter(filtro)
                .map(view -> view.installment().saldo())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
