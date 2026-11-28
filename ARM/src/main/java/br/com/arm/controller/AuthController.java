package br.com.arm.controller;

import br.com.arm.dto.ApiDtos.LoginRequest;
import br.com.arm.dto.ApiDtos.UsuarioDto;
import br.com.arm.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioService usuarios;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          UsuarioService usuarios) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.usuarios = usuarios;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken());
    }

    @PostMapping("/login")
    public UsuarioDto login(@RequestBody LoginRequest request,
                            HttpServletRequest servletRequest,
                            HttpServletResponse servletResponse) {
        if (request.email() == null || request.password() == null || request.profile() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe perfil, e-mail e senha.");
        }
        SecurityContextHolder.clearContext();
        if (servletRequest.getSession(false) != null) {
            servletRequest.getSession(false).invalidate();
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email().trim(), request.password()));
            String expected = "ROLE_" + request.profile().trim().toUpperCase();
            boolean profileMatches = authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals(expected));
            if (!profileMatches) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "O perfil selecionado não corresponde à conta informada.");
            }
            servletRequest.getSession(true);
            servletRequest.changeSessionId();
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, servletRequest, servletResponse);
            return usuarios.atual(authentication.getName());
        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail, perfil ou senha inválidos.");
        }
    }

    @GetMapping("/me")
    public UsuarioDto me(Authentication authentication) {
        return usuarios.atual(authentication.getName());
    }
}
