package com.example.demo.application.service;

import com.example.demo.application.ports.in.GetCustomerUseCase;
import com.example.demo.application.ports.in.GetReceivablePositionUseCase;
import com.example.demo.domain.model.ReceivablePosition;
import com.example.demo.domain.ports.out.ReceivableRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class GetReceivablePositionService implements GetReceivablePositionUseCase {

    private final ReceivableRepository receivableRepository;
    private final GetCustomerUseCase getCustomerUseCase;

    public GetReceivablePositionService(ReceivableRepository receivableRepository, GetCustomerUseCase getCustomerUseCase) {
        this.receivableRepository = receivableRepository;
        this.getCustomerUseCase = getCustomerUseCase;
    }

    @Override
    public ReceivablePosition execute(UUID clienteId, LocalDate dataBase) {
        if (clienteId != null) {
            // valida existência do cliente; lança CustomerNotFoundException (404) se ausente.
            getCustomerUseCase.execute(clienteId);
        }
        LocalDate base = dataBase == null ? LocalDate.now() : dataBase;
        return ReceivablePosition.calcular(receivableRepository.findOpenInstallments(clienteId), base, clienteId);
    }
}
