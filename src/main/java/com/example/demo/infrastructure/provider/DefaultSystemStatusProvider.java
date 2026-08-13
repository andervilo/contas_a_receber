package com.example.demo.infrastructure.provider;

import com.example.demo.domain.model.SystemStatus;
import com.example.demo.domain.ports.out.SystemStatusProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DefaultSystemStatusProvider implements SystemStatusProvider {

    private final String applicationName;

    public DefaultSystemStatusProvider(@Value("${spring.application.name:application}") String applicationName) {
        this.applicationName = applicationName;
    }

    @Override
    public SystemStatus currentStatus() {
        return new SystemStatus(applicationName, "UP", Instant.now());
    }
}
