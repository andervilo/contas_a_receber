package com.example.demo.api;

import com.example.demo.api.dto.SystemStatusResponse;
import com.example.demo.application.ports.in.GetSystemStatusUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system-status")
public class SystemStatusController {

    private final GetSystemStatusUseCase getSystemStatusUseCase;

    public SystemStatusController(GetSystemStatusUseCase getSystemStatusUseCase) {
        this.getSystemStatusUseCase = getSystemStatusUseCase;
    }

    @GetMapping
    public SystemStatusResponse getStatus() {
        return SystemStatusResponse.from(getSystemStatusUseCase.execute());
    }
}
