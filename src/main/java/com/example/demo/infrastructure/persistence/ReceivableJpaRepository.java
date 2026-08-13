package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.SituacaoTitulo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceivableJpaRepository extends JpaRepository<ReceivableEntity, UUID> {

    @EntityGraph(attributePaths = "parcelas")
    Optional<ReceivableEntity> findWithParcelasById(UUID id);

    @Query("""
            select distinct r
            from ReceivableEntity r
            left join fetch r.parcelas p
            where (:clienteId is null or r.clienteId = :clienteId)
              and (:situacao is null or r.situacao = :situacao)
              and (
                    (:vencimentoInicio is null and :vencimentoFim is null)
                    or exists (
                        select 1
                        from InstallmentEntity i
                        where i.receivable = r
                          and (:vencimentoInicio is null or i.dataVencimento >= :vencimentoInicio)
                          and (:vencimentoFim is null or i.dataVencimento <= :vencimentoFim)
                    )
              )
            """)
    List<ReceivableEntity> search(@Param("clienteId") UUID clienteId,
                                  @Param("situacao") SituacaoTitulo situacao,
                                  @Param("vencimentoInicio") LocalDate vencimentoInicio,
                                  @Param("vencimentoFim") LocalDate vencimentoFim);

    @Query("""
            select i
            from InstallmentEntity i
            join fetch i.receivable r
            where r.situacao <> com.example.demo.domain.model.SituacaoTitulo.CANCELADO
              and i.valorRecebido < i.valor
              and (:clienteId is null or r.clienteId = :clienteId)
            """)
    List<InstallmentEntity> findOpenInstallments(@Param("clienteId") UUID clienteId);
}
