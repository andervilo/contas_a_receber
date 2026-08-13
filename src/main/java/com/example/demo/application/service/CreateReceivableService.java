package com.example.demo.application.service;

import com.example.demo.application.ports.in.CreateReceivableCommand;
import com.example.demo.application.ports.in.CreateReceivableUseCase;
import com.example.demo.domain.exception.CustomerNotActiveException;
import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.ports.out.CustomerLookup;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateReceivableService implements CreateReceivableUseCase {

    private final ReceivableRepository receivableRepository;
    private final CustomerLookup customerLookup;

    public CreateReceivableService(ReceivableRepository receivableRepository, CustomerLookup customerLookup) {
        this.receivableRepository = receivableRepository;
        this.customerLookup = customerLookup;
    }

    @Transactional
    @Override
    public Receivable execute(CreateReceivableCommand command) {
        if (command.clienteId() == null) {
            throw new InvalidReceivableException("clienteId é obrigatório");
        }
        if (!customerLookup.existsActive(command.clienteId())) {
            throw new CustomerNotActiveException(command.clienteId());
        }
        Receivable receivable = Receivable.novo(
                command.clienteId(),
                command.numeroDocumento(),
                command.dataEmissao(),
                command.parcelas()
        );
        return receivableRepository.save(receivable);
    }
}
