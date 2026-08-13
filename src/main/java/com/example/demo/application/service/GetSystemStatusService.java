package com.example.demo.application.service;

import com.example.demo.application.ports.in.GetSystemStatusUseCase;
import com.example.demo.domain.model.SystemStatus;
import com.example.demo.domain.ports.out.SystemStatusProvider;
import org.springframework.stereotype.Service;

@Service
public class GetSystemStatusService implements GetSystemStatusUseCase {

    private final SystemStatusProvider systemStatusProvider;

    public GetSystemStatusService(SystemStatusProvider systemStatusProvider) {
        this.systemStatusProvider = systemStatusProvider;
    }

    @Override
    public SystemStatus execute() {
        return systemStatusProvider.currentStatus();
    }
}
