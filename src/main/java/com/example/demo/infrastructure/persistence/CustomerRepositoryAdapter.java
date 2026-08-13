package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.Customer;
import com.example.demo.domain.model.CustomerSearchFilter;
import com.example.demo.domain.ports.out.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    public CustomerRepositoryAdapter(CustomerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Customer save(Customer customer) {
        CustomerEntity saved = jpaRepository.save(toEntity(customer));
        return toDomain(saved);
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByDocumento(String documento) {
        return jpaRepository.existsByDocumento(documento);
    }

    @Override
    public List<Customer> search(CustomerSearchFilter filter) {
        if (filter != null && filter.documento() != null && !filter.documento().isBlank()) {
            String digits = filter.documento().replaceAll("\\D", "");
            return jpaRepository.findByDocumento(digits)
                    .map(this::toDomain)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (filter != null && filter.tipoPessoa() != null) {
            return jpaRepository.findByTipoPessoa(filter.tipoPessoa()).stream()
                    .map(this::toDomain)
                    .toList();
        }
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private CustomerEntity toEntity(Customer customer) {
        return new CustomerEntity(
                customer.id(),
                customer.tipoPessoa(),
                customer.documento().value(),
                customer.nome(),
                customer.email(),
                customer.ativo()
        );
    }

    private Customer toDomain(CustomerEntity entity) {
        return Customer.of(
                entity.getId(),
                entity.getTipoPessoa(),
                entity.getDocumento(),
                entity.getNome(),
                entity.getEmail(),
                entity.isAtivo()
        );
    }
}
