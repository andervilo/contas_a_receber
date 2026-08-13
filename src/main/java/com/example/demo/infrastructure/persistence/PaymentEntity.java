package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.FormaRecebimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "payment")
public class PaymentEntity {

    @Id
    private UUID id;

    @Column(name = "installment_id", nullable = false)
    private UUID installmentId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_recebimento", nullable = false)
    private LocalDate dataRecebimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_recebimento", nullable = false)
    private FormaRecebimento formaRecebimento;

    protected PaymentEntity() {
    }

    public PaymentEntity(UUID id, UUID installmentId, BigDecimal valor, LocalDate dataRecebimento, FormaRecebimento formaRecebimento) {
        this.id = id;
        this.installmentId = installmentId;
        this.valor = valor;
        this.dataRecebimento = dataRecebimento;
        this.formaRecebimento = formaRecebimento;
    }

    public UUID getId() {
        return id;
    }

    public UUID getInstallmentId() {
        return installmentId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataRecebimento() {
        return dataRecebimento;
    }

    public FormaRecebimento getFormaRecebimento() {
        return formaRecebimento;
    }
}
