package com.example.demo.application.service;

import com.example.demo.application.ports.in.RegisterPaymentCommand;
import com.example.demo.application.ports.in.RegisterPaymentUseCase;
import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.model.PaymentResult;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.ports.out.PaymentRepository;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterPaymentService implements RegisterPaymentUseCase {

    private final ReceivableRepository receivableRepository;
    private final PaymentRepository paymentRepository;

    public RegisterPaymentService(ReceivableRepository receivableRepository, PaymentRepository paymentRepository) {
        this.receivableRepository = receivableRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    @Override
    public PaymentResult execute(RegisterPaymentCommand command) {
        validar(command);
        Receivable receivable = receivableRepository.findById(command.tituloId())
                .orElseThrow(() -> new com.example.demo.domain.exception.ReceivableNotFoundException(command.tituloId()));
        PaymentResult result = receivable.registrarRecebimento(
                command.parcelaId(),
                command.valor(),
                command.dataRecebimento(),
                command.formaRecebimento()
        );
        paymentRepository.save(result.payment());
        receivableRepository.save(result.receivable());
        return result;
    }

    private void validar(RegisterPaymentCommand command) {
        if (command.tituloId() == null) {
            throw new InvalidReceivableException("tituloId é obrigatório");
        }
        if (command.parcelaId() == null) {
            throw new InvalidReceivableException("parcelaId é obrigatório");
        }
        if (command.valor() == null) {
            throw new InvalidReceivableException("valor é obrigatório");
        }
        if (command.dataRecebimento() == null) {
            throw new InvalidReceivableException("dataRecebimento é obrigatória");
        }
        if (command.formaRecebimento() == null) {
            throw new InvalidReceivableException("formaRecebimento é obrigatória");
        }
    }
}
