package com.example.demo.api;

import com.example.demo.api.dto.PaymentResponse;
import com.example.demo.api.dto.RegisterPaymentRequest;
import com.example.demo.application.ports.in.RegisterPaymentUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/titulos/{tituloId}/parcelas/{parcelaId}/recebimentos")
@Tag(name = "Recebimentos", description = "Registro de recebimentos de parcelas de títulos")
public class PaymentController {

    private final RegisterPaymentUseCase registerPaymentUseCase;

    public PaymentController(RegisterPaymentUseCase registerPaymentUseCase) {
        this.registerPaymentUseCase = registerPaymentUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar recebimento", description = "Registra um recebimento (total ou parcial) para uma parcela de um título")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recebimento registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Valor do recebimento excede o saldo da parcela"),
            @ApiResponse(responseCode = "404", description = "Título ou parcela não encontrados"),
            @ApiResponse(responseCode = "409", description = "Título não está em situação que permita recebimento")
    })
    public PaymentResponse register(@Parameter(description = "Identificador do título") @PathVariable UUID tituloId,
                                    @Parameter(description = "Identificador da parcela") @PathVariable UUID parcelaId,
                                    @RequestBody RegisterPaymentRequest request) {
        return PaymentResponse.from(registerPaymentUseCase.execute(request.toCommand(tituloId, parcelaId)));
    }
}

