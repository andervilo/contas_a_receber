package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.NovaParcela;
import com.example.demo.domain.model.OpenInstallmentView;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ReceivableRepositoryAdapter implements ReceivableRepository {

    private final ReceivableJpaRepository jpaRepository;

    public ReceivableRepositoryAdapter(ReceivableJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Receivable save(Receivable receivable) {
        ReceivableEntity saved = jpaRepository.save(toEntity(receivable));
        return toDomain(saved);
    }

    @Override
    public Optional<Receivable> findById(UUID id) {
        return jpaRepository.findWithParcelasById(id).map(this::toDomain);
    }

    @Override
    public List<Receivable> search(ReceivableSearchFilter filter) {
        ReceivableSearchFilter actual = filter == null ? new ReceivableSearchFilter(null, null, null, null) : filter;
        return jpaRepository.search(
                        actual.clienteId(),
                        actual.situacao(),
                        actual.vencimentoInicio(),
                        actual.vencimentoFim())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<OpenInstallmentView> findOpenInstallments(UUID clienteId) {
        return jpaRepository.findOpenInstallments(clienteId).stream()
                .map(installmentEntity -> new OpenInstallmentView(
                        installmentEntity.getReceivable().getId(),
                        Installment.of(
                                installmentEntity.getId(),
                                installmentEntity.getNumero(),
                                installmentEntity.getValor(),
                                installmentEntity.getDataVencimento(),
                                installmentEntity.getValorRecebido(),
                                installmentEntity.getSituacao()
                        )
                ))
                .toList();
    }

    private ReceivableEntity toEntity(Receivable receivable) {
        ReceivableEntity entity = new ReceivableEntity(
                receivable.id(),
                receivable.clienteId(),
                receivable.numeroDocumento(),
                receivable.valorTotal(),
                receivable.dataEmissao(),
                receivable.situacao(),
                List.of()
        );
        List<InstallmentEntity> parcelas = receivable.parcelas().stream()
                .map(parcela -> new InstallmentEntity(
                        parcela.id(),
                        entity,
                        parcela.numero(),
                        parcela.valor(),
                        parcela.dataVencimento(),
                        parcela.valorRecebido(),
                        parcela.situacao()
                ))
                .toList();
        entity.setParcelas(parcelas);
        return entity;
    }

    private Receivable toDomain(ReceivableEntity entity) {
        List<Installment> parcelas = entity.getParcelas().stream()
                .map(parcela -> Installment.of(
                        parcela.getId(),
                        parcela.getNumero(),
                        parcela.getValor(),
                        parcela.getDataVencimento(),
                        parcela.getValorRecebido(),
                        parcela.getSituacao()
                ))
                .toList();
        return Receivable.of(
                entity.getId(),
                entity.getClienteId(),
                entity.getNumeroDocumento(),
                entity.getValorTotal(),
                entity.getDataEmissao(),
                entity.getSituacao(),
                parcelas
        );
    }
}
