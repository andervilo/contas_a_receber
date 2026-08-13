package com.example.demo.domain.model;

import java.time.Instant;

public record SystemStatus(
        String application,
        String status,
        Instant checkedAt
) {
}
