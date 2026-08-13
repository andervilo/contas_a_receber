package com.example.demo.application.ports.in;

import com.example.demo.domain.model.SystemStatus;

public interface GetSystemStatusUseCase {
    SystemStatus execute();
}
