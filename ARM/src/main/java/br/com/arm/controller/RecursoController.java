package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.RecursoDto;
import br.com.arm.dto.ApiDtos.RecursoRequest;
import br.com.arm.dto.ApiDtos.RecursoStatusRequest;
import br.com.arm.service.RecursoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recursos")
public class RecursoController {
    private final RecursoService service;
    public RecursoController(RecursoService service) { this.service = service; }

    @GetMapping
    public List<RecursoDto> listar(Authentication auth) { return service.listar(auth.getName()); }

    @PostMapping
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public RecursoDto criar(@Valid @RequestBody RecursoRequest request, Authentication auth) {
        return service.criar(request, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public RecursoDto atualizar(@PathVariable Long id, @Valid @RequestBody RecursoRequest request, Authentication auth) {
        return service.atualizar(id, request, auth.getName());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public RecursoDto alterarStatus(@PathVariable Long id, @RequestBody RecursoStatusRequest request, Authentication auth) {
        return service.alterarStatus(id, request.status(), auth.getName());
    }
}
