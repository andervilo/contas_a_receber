package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.SituacaoParcela;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "installment")
public class InstallmentEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receivable_id", nullable = false)
    private ReceivableEntity receivable;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Column(name = "valor_recebido", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorRecebido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoParcela situacao;

    protected InstallmentEntity() {
    }

    public InstallmentEntity(UUID id,
                             ReceivableEntity receivable,
                             Integer numero,
                             BigDecimal valor,
                             LocalDate dataVencimento,
                             BigDecimal valorRecebido,
                             SituacaoParcela situacao) {
        this.id = id;
        this.receivable = receivable;
        this.numero = numero;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.valorRecebido = valorRecebido;
        this.situacao = situacao;
    }

    public UUID getId() {
        return id;
    }

    public ReceivableEntity getReceivable() {
        return receivable;
    }

    public Integer getNumero() {
        return numero;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public BigDecimal getValorRecebido() {
        return valorRecebido;
    }

    public SituacaoParcela getSituacao() {
        return situacao;
    }
}
