package com.example.demo.domain.model;

import com.example.demo.domain.exception.InstallmentNotInReceivableException;
import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.exception.PaymentExceedsBalanceException;
import com.example.demo.domain.exception.ReceivableNotReceivableException;
import com.example.demo.domain.exception.ReceivableNotCancelableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record Receivable(
        UUID id,
        UUID clienteId,
        String numeroDocumento,
        BigDecimal valorTotal,
        LocalDate dataEmissao,
        SituacaoTitulo situacao,
        List<Installment> parcelas
) {

    public static Receivable novo(UUID clienteId, String numeroDocumento, LocalDate dataEmissao, List<NovaParcela> novasParcelas) {
        if (clienteId == null) {
            throw new InvalidReceivableException("clienteId é obrigatório");
        }
        String numeroDocumentoNormalizado = numeroDocumento == null ? "" : numeroDocumento.trim();
        if (numeroDocumentoNormalizado.isEmpty()) {
            throw new InvalidReceivableException("numeroDocumento é obrigatório");
        }
        if (dataEmissao == null) {
            throw new InvalidReceivableException("dataEmissao é obrigatória");
        }
        if (novasParcelas == null || novasParcelas.isEmpty()) {
            throw new InvalidReceivableException("é necessário informar ao menos uma parcela");
        }
        validarParcelas(novasParcelas);
        List<Installment> parcelas = novasParcelas.stream()
                .map(Installment::nova)
                .sorted(Comparator.comparing(Installment::numero))
                .toList();
        BigDecimal valorTotal = parcelas.stream()
                .map(Installment::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new Receivable(
                UUID.randomUUID(),
                clienteId,
                numeroDocumentoNormalizado,
                valorTotal,
                dataEmissao,
                SituacaoTitulo.EM_ABERTO,
                List.copyOf(parcelas)
        );
    }

    public static Receivable of(UUID id,
                                UUID clienteId,
                                String numeroDocumento,
                                BigDecimal valorTotal,
                                LocalDate dataEmissao,
                                SituacaoTitulo situacao,
                                List<Installment> parcelas) {
        return new Receivable(
                id,
                clienteId,
                numeroDocumento,
                normalize(valorTotal),
                dataEmissao,
                situacao,
                parcelas == null ? List.of() : List.copyOf(parcelas)
        );
    }

    public Receivable cancelar() {
        if (situacao == SituacaoTitulo.RECEBIDO || situacao == SituacaoTitulo.CANCELADO) {
            throw new ReceivableNotCancelableException(id);
        }
        boolean possuiRecebimento = parcelas.stream()
                .anyMatch(parcela -> parcela.valorRecebido().compareTo(BigDecimal.ZERO) > 0);
        if (possuiRecebimento) {
            throw new ReceivableNotCancelableException(id);
        }
        return new Receivable(id, clienteId, numeroDocumento, valorTotal, dataEmissao, SituacaoTitulo.CANCELADO, parcelas);
    }

    public PaymentResult registrarRecebimento(UUID parcelaId, BigDecimal valor, LocalDate dataRecebimento, FormaRecebimento formaRecebimento) {
        if (situacao == SituacaoTitulo.RECEBIDO || situacao == SituacaoTitulo.CANCELADO) {
            throw new ReceivableNotReceivableException(id);
        }
        Installment parcela = parcelas.stream()
                .filter(item -> item.id().equals(parcelaId))
                .findFirst()
                .orElseThrow(() -> new InstallmentNotInReceivableException(id, parcelaId));
        BigDecimal valorNormalizado = normalize(valor);
        if (valorNormalizado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidReceivableException("valor do recebimento deve ser maior que zero");
        }
        BigDecimal saldo = parcela.saldo();
        if (valorNormalizado.compareTo(saldo) > 0) {
            throw new PaymentExceedsBalanceException(valorNormalizado, saldo);
        }
        Installment parcelaAtualizada = parcela.registrarRecebimento(valorNormalizado);
        List<Installment> parcelasAtualizadas = parcelas.stream()
                .map(item -> item.id().equals(parcelaId) ? parcelaAtualizada : item)
                .toList();
        SituacaoTitulo novaSituacao = calcularSituacao(parcelasAtualizadas);
        Receivable receivableAtualizado = new Receivable(id, clienteId, numeroDocumento, valorTotal, dataEmissao, novaSituacao, parcelasAtualizadas);
        Payment payment = Payment.novo(parcelaId, valorNormalizado, dataRecebimento, formaRecebimento);
        return new PaymentResult(payment, receivableAtualizado, parcelaAtualizada, parcelaAtualizada.saldo());
    }

    public SituacaoTitulo situacaoEm(LocalDate dataBase) {
        if (situacao == SituacaoTitulo.CANCELADO || situacao == SituacaoTitulo.RECEBIDO) {
            return situacao;
        }
        if (parcelas.stream().allMatch(parcela -> parcela.situacao() == SituacaoParcela.RECEBIDO)) {
            return SituacaoTitulo.RECEBIDO;
        }
        if (parcelas.stream().anyMatch(parcela -> parcela.valorRecebido().compareTo(BigDecimal.ZERO) > 0)) {
            return SituacaoTitulo.PARCIALMENTE_RECEBIDO;
        }
        return situacao;
    }

    private static void validarParcelas(List<NovaParcela> novasParcelas) {
        Set<Integer> numeros = new HashSet<>();
        for (NovaParcela parcela : novasParcelas) {
            if (parcela == null) {
                throw new InvalidReceivableException("parcela inválida");
            }
            if (!numeros.add(parcela.numero())) {
                throw new InvalidReceivableException("numero de parcela duplicado");
            }
        }
        List<Integer> ordenados = new ArrayList<>(numeros);
        ordenados.sort(Integer::compareTo);
        for (int i = 0; i < ordenados.size(); i++) {
            if (ordenados.get(i) != i + 1) {
                throw new InvalidReceivableException("numero das parcelas deve ser sequencial iniciando em 1");
            }
        }
    }

    private static BigDecimal normalize(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private static SituacaoTitulo calcularSituacao(List<Installment> parcelas) {
        if (parcelas.stream().allMatch(parcela -> parcela.situacao() == SituacaoParcela.RECEBIDO)) {
            return SituacaoTitulo.RECEBIDO;
        }
        if (parcelas.stream().anyMatch(parcela -> parcela.valorRecebido().compareTo(BigDecimal.ZERO) > 0)) {
            return SituacaoTitulo.PARCIALMENTE_RECEBIDO;
        }
        return SituacaoTitulo.EM_ABERTO;
    }
}
