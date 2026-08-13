package com.example.demo.domain.ports.out;

import com.example.demo.domain.model.SystemStatus;

public interface SystemStatusProvider {
    SystemStatus currentStatus();
}
