package br.com.arm.config;

import br.com.arm.model.Usuario;
import br.com.arm.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Revalida o estado da conta e o perfil da sessão antes de atender chamadas da API.
 * Isso impede que sessões antigas mantenham acesso após desativação ou mudança de perfil.
 */
public class ActiveAccountFilter extends OncePerRequestFilter {
    private final UsuarioRepository usuarios;

    public ActiveAccountFilter(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith(request.getContextPath() + "/api/")
                || path.equals(request.getContextPath() + "/api/auth/csrf")
                || path.equals(request.getContextPath() + "/api/auth/login");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            Usuario usuario = usuarios.findByEmailIgnoreCase(authentication.getName()).orElse(null);
            boolean active = usuario != null && usuario.isAtivo();
            boolean profileMatches = active && authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(authority -> authority.equals("ROLE_" + usuario.getPerfil().name()));

            if (!active || !profileMatches) {
                SecurityContextHolder.clearContext();
                if (request.getSession(false) != null) request.getSession(false).invalidate();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"A conta foi desativada ou teve seu perfil alterado. Entre novamente.\"}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
