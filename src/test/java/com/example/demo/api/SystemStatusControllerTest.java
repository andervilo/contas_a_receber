package com.example.demo.api;

import com.example.demo.application.ports.in.GetSystemStatusUseCase;
import com.example.demo.domain.model.SystemStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SystemStatusControllerTest {

    @Test
    void shouldReturnSystemStatus() {
        GetSystemStatusUseCase useCase = () -> new SystemStatus(
                "demo",
                "UP",
                Instant.parse("2026-01-01T00:00:00Z")
        );
        SystemStatusController controller = new SystemStatusController(useCase);

        var response = controller.getStatus();

        assertThat(response.application()).isEqualTo("demo");
        assertThat(response.status()).isEqualTo("UP");
        assertThat(response.checkedAt()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
    }
}
