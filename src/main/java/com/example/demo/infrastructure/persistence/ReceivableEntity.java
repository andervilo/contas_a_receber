package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.SituacaoTitulo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "receivable")
public class ReceivableEntity {

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "numero_documento", nullable = false)
    private String numeroDocumento;

    @Column(name = "valor_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoTitulo situacao;

    @OneToMany(mappedBy = "receivable", fetch = FetchType.LAZY, cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero asc")
    private List<InstallmentEntity> parcelas = new ArrayList<>();

    protected ReceivableEntity() {
    }

    public ReceivableEntity(UUID id,
                            UUID clienteId,
                            String numeroDocumento,
                            BigDecimal valorTotal,
                            LocalDate dataEmissao,
                            SituacaoTitulo situacao,
                            List<InstallmentEntity> parcelas) {
        this.id = id;
        this.clienteId = clienteId;
        this.numeroDocumento = numeroDocumento;
        this.valorTotal = valorTotal;
        this.dataEmissao = dataEmissao;
        this.situacao = situacao;
        setParcelas(parcelas);
    }

    public UUID getId() {
        return id;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public SituacaoTitulo getSituacao() {
        return situacao;
    }

    public List<InstallmentEntity> getParcelas() {
        return parcelas;
    }

    public void setParcelas(List<InstallmentEntity> parcelas) {
        this.parcelas = new ArrayList<>();
        if (parcelas != null) {
            for (InstallmentEntity parcela : parcelas) {
                this.parcelas.add(parcela);
            }
        }
    }
}
