package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.TipoPessoa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, UUID> {

    boolean existsByDocumento(String documento);

    Optional<CustomerEntity> findByDocumento(String documento);

    List<CustomerEntity> findByTipoPessoa(TipoPessoa tipoPessoa);

    boolean existsByIdAndAtivoTrue(UUID id);
}
