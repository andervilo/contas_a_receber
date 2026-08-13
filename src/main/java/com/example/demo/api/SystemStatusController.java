package com.example.demo.api;

import com.example.demo.api.dto.SystemStatusResponse;
import com.example.demo.application.ports.in.GetSystemStatusUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system-status")
@Tag(name = "Status do Sistema", description = "Verificação de disponibilidade da aplicação")
public class SystemStatusController {

    private final GetSystemStatusUseCase getSystemStatusUseCase;

    public SystemStatusController(GetSystemStatusUseCase getSystemStatusUseCase) {
        this.getSystemStatusUseCase = getSystemStatusUseCase;
    }

    @GetMapping
    @Operation(summary = "Consultar status do sistema")
    public SystemStatusResponse getStatus() {
        return SystemStatusResponse.from(getSystemStatusUseCase.execute());
    }
}
