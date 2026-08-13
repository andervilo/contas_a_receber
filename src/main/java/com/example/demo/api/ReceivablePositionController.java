package com.example.demo.api;

import com.example.demo.api.dto.ReceivablePositionResponse;
import com.example.demo.application.ports.in.GetReceivablePositionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/contas-a-receber")
@Tag(name = "Posição de Contas a Receber", description = "Consulta consolidada da posição de contas a receber")
public class ReceivablePositionController {

    private final GetReceivablePositionUseCase getReceivablePositionUseCase;

    public ReceivablePositionController(GetReceivablePositionUseCase getReceivablePositionUseCase) {
        this.getReceivablePositionUseCase = getReceivablePositionUseCase;
    }

    @GetMapping("/posicao")
    @Operation(summary = "Consultar posição de contas a receber",
            description = "Consolida totais em aberto, vencido e a vencer para um cliente ou para todos os clientes, em uma data base")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Posição calculada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Data base inválida"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public ReceivablePositionResponse posicao(@Parameter(description = "Identificador do cliente (opcional; se ausente, consolida todos)") @RequestParam(required = false) UUID clienteId,
                                              @Parameter(description = "Data base para o cálculo (default: hoje)") @RequestParam(required = false) LocalDate dataBase) {
        return ReceivablePositionResponse.from(getReceivablePositionUseCase.execute(clienteId, dataBase));
    }
}
