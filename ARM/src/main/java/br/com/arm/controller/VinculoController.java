package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.VinculoDto;
import br.com.arm.dto.ApiDtos.VinculoRequest;
import br.com.arm.service.VinculoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vinculos")
@PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
public class VinculoController {
    private final VinculoService service;
    public VinculoController(VinculoService service) { this.service = service; }

    @GetMapping
    public List<VinculoDto> listar() { return service.listar(); }

    @PostMapping
    public VinculoDto criar(@RequestBody VinculoRequest request, Authentication auth) {
        return service.criar(request, auth.getName());
    }

    @DeleteMapping("/funcionario/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desvincular(@PathVariable Long userId, Authentication auth) {
        service.desvincular(userId, auth.getName());
    }
}
