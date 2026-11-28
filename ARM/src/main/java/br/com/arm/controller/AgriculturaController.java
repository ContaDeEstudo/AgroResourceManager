package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.SmartFarmingDto;
import br.com.arm.service.AgriculturaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/smartfarming")
@PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
public class AgriculturaController {
    private final AgriculturaService service;

    public AgriculturaController(AgriculturaService service) {
        this.service = service;
    }

    @GetMapping
    public SmartFarmingDto consultar() {
        return service.consultar();
    }

    @PostMapping("/telemetria/atualizar")
    public SmartFarmingDto atualizarLeituras(Authentication authentication) {
        return service.atualizarLeituras(authentication.getName());
    }

    @PostMapping("/irrigacao/programar")
    public SmartFarmingDto programarIrrigacao(Authentication authentication) {
        return service.programarIrrigacao(authentication.getName());
    }

    @PatchMapping("/alertas/informativos/visualizar")
    public SmartFarmingDto marcarInformativosComoVistos() {
        return service.marcarInformativosComoVistos();
    }
}
