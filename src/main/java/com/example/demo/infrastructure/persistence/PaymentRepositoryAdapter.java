package com.example.demo.infrastructure.persistence;

import com.example.demo.domain.model.Payment;
import com.example.demo.domain.ports.out.PaymentRepository;
import org.springframework.stereotype.Component;

@Component
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final PaymentJpaRepository jpaRepository;

    public PaymentRepositoryAdapter(PaymentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity saved = jpaRepository.save(new PaymentEntity(
                payment.id(),
                payment.parcelaId(),
                payment.valor(),
                payment.dataRecebimento(),
                payment.formaRecebimento()
        ));
        return new Payment(
                saved.getId(),
                saved.getInstallmentId(),
                saved.getValor(),
                saved.getDataRecebimento(),
                saved.getFormaRecebimento()
        );
    }
}
