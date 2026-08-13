package com.example.demo.api.dto;

import com.example.demo.domain.model.SystemStatus;

import java.time.Instant;

public record SystemStatusResponse(
        String application,
        String status,
        Instant checkedAt
) {
    public static SystemStatusResponse from(SystemStatus systemStatus) {
        return new SystemStatusResponse(
                systemStatus.application(),
                systemStatus.status(),
                systemStatus.checkedAt()
        );
    }
}
