package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.HistoricoDto;
import br.com.arm.dto.ApiDtos.HistoricoRequest;
import br.com.arm.service.HistoricoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/historico")
public class HistoricoController {
    private final HistoricoService service;
    public HistoricoController(HistoricoService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public List<HistoricoDto> listar() { return service.listarGeral(); }

    @GetMapping("/meu")
    @PreAuthorize("hasRole('FUNCIONARIO')")
    public List<HistoricoDto> meu(Authentication auth) { return service.listarDoFuncionario(auth.getName()); }

    @PostMapping
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public HistoricoDto registrar(@RequestBody(required = false) HistoricoRequest request, Authentication auth) {
        if (request == null || request.item() == null || request.item().isBlank()
                || request.action() == null || request.action().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o item e a ação do histórico.");
        }
        return service.registrar(auth.getName(), request.item(), request.action(), null);
    }
}
