package com.example.demo.api;

import com.example.demo.api.dto.CreateReceivableRequest;
import com.example.demo.api.dto.ReceivableResponse;
import com.example.demo.application.ports.in.CancelReceivableUseCase;
import com.example.demo.application.ports.in.CreateReceivableUseCase;
import com.example.demo.application.ports.in.GetReceivableUseCase;
import com.example.demo.application.ports.in.SearchReceivablesUseCase;
import com.example.demo.domain.model.Installment;
import com.example.demo.domain.model.NovaParcela;
import com.example.demo.domain.model.Receivable;
import com.example.demo.domain.model.ReceivableSearchFilter;
import com.example.demo.domain.model.SituacaoParcela;
import com.example.demo.domain.model.SituacaoTitulo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class ReceivableControllerTest {

    @Test
    void shouldCreateReceivableAndMapResponse() {
        Receivable receivable = sampleReceivable();
        CreateReceivableUseCase createUseCase = command -> receivable;
        GetReceivableUseCase getUseCase = id -> receivable;
        SearchReceivablesUseCase searchUseCase = filter -> List.of(receivable);
        CancelReceivableUseCase cancelUseCase = id -> receivable;
        ReceivableController controller = new ReceivableController(createUseCase, getUseCase, searchUseCase, cancelUseCase);

        ReceivableResponse response = controller.create(new CreateReceivableRequest(
                receivable.clienteId(),
                receivable.numeroDocumento(),
                receivable.dataEmissao(),
                List.of(new CreateReceivableRequest.InstallmentRequest(1, new BigDecimal("100.00"), LocalDate.of(2026, 9, 13)))
        ));

        assertThat(response.id()).isEqualTo(receivable.id());
        assertThat(response.situacao()).isEqualTo(SituacaoTitulo.EM_ABERTO);
        assertThat(response.parcelas()).hasSize(1);
    }

    @Test
    void shouldReturnReceivableById() {
        Receivable receivable = sampleReceivable();
        ReceivableController controller = new ReceivableController(
                command -> receivable,
                id -> receivable,
                filter -> List.of(receivable),
                id -> receivable);

        ReceivableResponse response = controller.getById(UUID.randomUUID());

        assertThat(response.numeroDocumento()).isEqualTo("FAT-2026-001");
    }

    @Test
    void shouldSearchReceivables() {
        Receivable receivable = sampleReceivable();
        AtomicReference<ReceivableSearchFilter> captured = new AtomicReference<>();
        ReceivableController controller = new ReceivableController(
                command -> receivable,
                id -> receivable,
                filter -> {
                    captured.set(filter);
                    return List.of(receivable);
                },
                id -> receivable);

        List<ReceivableResponse> responses = controller.search(receivable.clienteId(), SituacaoTitulo.EM_ABERTO, null, null);

        assertThat(responses).hasSize(1);
        assertThat(captured.get().clienteId()).isEqualTo(receivable.clienteId());
    }

    @Test
    void shouldPassDateRangeFiltersToUseCase() {
        Receivable receivable = sampleReceivable();
        AtomicReference<ReceivableSearchFilter> captured = new AtomicReference<>();
        ReceivableController controller = new ReceivableController(
                command -> receivable,
                id -> receivable,
                filter -> {
                    captured.set(filter);
                    return List.of(receivable);
                },
                id -> receivable);

        controller.search(null, null, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30));

        assertThat(captured.get().vencimentoInicio()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(captured.get().vencimentoFim()).isEqualTo(LocalDate.of(2026, 9, 30));
    }

    @Test
    void shouldCancelReceivable() {
        Receivable receivable = sampleReceivable();
        ReceivableController controller = new ReceivableController(
                command -> receivable,
                id -> receivable,
                filter -> List.of(receivable),
                id -> Receivable.of(
                        receivable.id(),
                        receivable.clienteId(),
                        receivable.numeroDocumento(),
                        receivable.valorTotal(),
                        receivable.dataEmissao(),
                        SituacaoTitulo.CANCELADO,
                        receivable.parcelas()));

        ReceivableResponse response = controller.cancel(UUID.randomUUID());

        assertThat(response.situacao()).isEqualTo(SituacaoTitulo.CANCELADO);
    }

    @Test
    void shouldDeriveVencidoOnRead() {
        Receivable receivable = Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.now().minusDays(1),
                        BigDecimal.ZERO,
                        SituacaoParcela.EM_ABERTO))
        );
        ReceivableController controller = new ReceivableController(
                command -> receivable,
                id -> receivable,
                filter -> List.of(receivable),
                id -> receivable);

        ReceivableResponse response = controller.getById(UUID.randomUUID());

        assertThat(response.parcelas().getFirst().situacao()).isEqualTo(SituacaoParcela.VENCIDO);
    }

    private static Receivable sampleReceivable() {
        return Receivable.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "FAT-2026-001",
                new BigDecimal("100.00"),
                LocalDate.of(2026, 8, 13),
                SituacaoTitulo.EM_ABERTO,
                List.of(Installment.of(
                        UUID.randomUUID(),
                        1,
                        new BigDecimal("100.00"),
                        LocalDate.of(2026, 9, 13),
                        BigDecimal.ZERO,
                        SituacaoParcela.EM_ABERTO))
        );
    }
}
