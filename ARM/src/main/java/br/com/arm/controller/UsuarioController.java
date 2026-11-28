package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.UsuarioDto;
import br.com.arm.dto.ApiDtos.UsuarioRequest;
import br.com.arm.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping("/equipe")
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public List<UsuarioDto> equipe(Authentication auth) { return service.listarEquipe(auth.getName()); }

    @PostMapping
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public UsuarioDto criar(@Valid @RequestBody UsuarioRequest request, Authentication auth) {
        return service.criar(request, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public UsuarioDto atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request, Authentication auth) {
        return service.atualizar(id, request, auth.getName());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
    public UsuarioDto alterarStatus(@PathVariable Long id, @RequestBody(required = false) Map<String, Boolean> body, Authentication auth) {
        if (body == null || !body.containsKey("active") || body.get("active") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o novo status do usuário.");
        }
        return service.alterarAtivo(id, body.get("active"), auth.getName());
    }
}
