package com.example.demo.api;

import com.example.demo.api.dto.ReceivablePositionResponse;
import com.example.demo.application.ports.in.GetReceivablePositionUseCase;
import com.example.demo.domain.model.ReceivablePosition;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class ReceivablePositionControllerTest {

    @Test
    void shouldReturnPositionResponse() {
        ReceivablePosition position = new ReceivablePosition(
                LocalDate.of(2026, 9, 30),
                null,
                new BigDecimal("190.00"),
                new BigDecimal("40.00"),
                new BigDecimal("150.00"),
                1,
                1
        );
        GetReceivablePositionUseCase useCase = (clienteId, dataBase) -> position;
        ReceivablePositionController controller = new ReceivablePositionController(useCase);

        ReceivablePositionResponse response = controller.posicao(null, LocalDate.of(2026, 9, 30));

        assertThat(response.totalEmAberto()).isEqualByComparingTo("190.00");
        assertThat(response.totalVencido()).isEqualByComparingTo("40.00");
        assertThat(response.totalAVencer()).isEqualByComparingTo("150.00");
        assertThat(response.clienteId()).isNull();
    }

    @Test
    void shouldPassClienteIdAndDataBaseToUseCase() {
        UUID clienteId = UUID.randomUUID();
        LocalDate dataBase = LocalDate.of(2026, 9, 30);
        AtomicReference<UUID> capturedClienteId = new AtomicReference<>();
        AtomicReference<LocalDate> capturedDataBase = new AtomicReference<>();
        GetReceivablePositionUseCase useCase = (id, base) -> {
            capturedClienteId.set(id);
            capturedDataBase.set(base);
            return new ReceivablePosition(base, id, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0);
        };
        ReceivablePositionController controller = new ReceivablePositionController(useCase);

        controller.posicao(clienteId, dataBase);

        assertThat(capturedClienteId.get()).isEqualTo(clienteId);
        assertThat(capturedDataBase.get()).isEqualTo(dataBase);
    }
}
