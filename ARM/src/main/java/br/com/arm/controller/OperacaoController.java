package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.OperacaoDto;
import br.com.arm.dto.ApiDtos.OperacaoRequest;
import br.com.arm.service.OperacaoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operacoes")
@PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
public class OperacaoController {
    private final OperacaoService service;
    public OperacaoController(OperacaoService service) { this.service = service; }

    @GetMapping
    public List<OperacaoDto> listar() { return service.listar(); }

    @PostMapping
    public OperacaoDto criar(@RequestBody OperacaoRequest request, Authentication auth) {
        return service.criar(request, auth.getName());
    }

    @PatchMapping("/{id}/iniciar")
    public OperacaoDto iniciar(@PathVariable Long id, Authentication auth) {
        return service.iniciar(id, auth.getName());
    }

    @PatchMapping("/{id}/concluir")
    public OperacaoDto concluir(@PathVariable Long id, Authentication auth) {
        return service.concluir(id, auth.getName());
    }
}
