package br.com.arm.service;

import br.com.arm.dto.ApiDtos.UsuarioDto;
import br.com.arm.dto.ApiDtos.UsuarioRequest;
import br.com.arm.model.*;
import br.com.arm.repository.FuncionarioRepository;
import br.com.arm.repository.RecursoRepository;
import br.com.arm.repository.UsuarioRepository;
import br.com.arm.repository.VinculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final FuncionarioRepository funcionarios;
    private final RecursoRepository recursos;
    private final VinculoRepository vinculos;
    private final PasswordEncoder passwordEncoder;
    private final HistoricoService historico;

    public UsuarioService(UsuarioRepository usuarios, FuncionarioRepository funcionarios,
                          RecursoRepository recursos, VinculoRepository vinculos,
                          PasswordEncoder passwordEncoder, HistoricoService historico) {
        this.usuarios = usuarios;
        this.funcionarios = funcionarios;
        this.recursos = recursos;
        this.vinculos = vinculos;
        this.passwordEncoder = passwordEncoder;
        this.historico = historico;
    }

    @Transactional(readOnly = true)
    public UsuarioDto atual(String email) {
        return toDto(buscarPorEmail(email));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listarEquipe(String actorEmail) {
        Usuario actor = buscarPorEmail(actorEmail);
        return usuarios.findAll().stream()
                .filter(u -> u.getPerfil() != Perfil.GERENTE)
                .filter(u -> actor.getPerfil() == Perfil.GERENTE || u.getPerfil() == Perfil.FUNCIONARIO)
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public UsuarioDto criar(UsuarioRequest request, String actorEmail) {
        Usuario actor = buscarPorEmail(actorEmail);
        validarDados(request, true);
        Perfil perfil = parsePerfil(request.profile());
        validarPermissaoCriacao(actor, perfil);
        String email = request.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse e-mail.");
        }
        Usuario usuario = new Usuario(request.name().trim(), email,
                passwordEncoder.encode(request.password()), perfil);
        usuario = usuarios.save(usuario);
        if (perfil == Perfil.FUNCIONARIO) criarOuReativarFuncionario(usuario, request.phone());
        historico.registrar(actorEmail, "Usuários", "Usuário criado: " + usuario.getNome(), null);
        return toDto(usuario);
    }

    @Transactional
    public UsuarioDto atualizar(Long id, UsuarioRequest request, String actorEmail) {
        Usuario actor = buscarPorEmail(actorEmail);
        Usuario target = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        validarAlvo(actor, target);
        validarDados(request, false);
        String email = request.email().trim().toLowerCase();
        usuarios.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(target.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse e-mail.");
            }
        });
        Perfil nextProfile = request.profile() == null || request.profile().isBlank()
                ? target.getPerfil() : parsePerfil(request.profile());
        validarPermissaoCriacao(actor, nextProfile);

        Perfil oldProfile = target.getPerfil();
        target.setNome(request.name().trim());
        target.setEmail(email);
        target.setPerfil(nextProfile);
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve possuir pelo menos 6 caracteres.");
            }
            target.setSenha(passwordEncoder.encode(request.password()));
        }
        usuarios.save(target);

        if (oldProfile == Perfil.FUNCIONARIO && nextProfile != Perfil.FUNCIONARIO) {
            funcionarios.findByUsuarioId(target.getId()).ifPresent(funcionario -> {
                vinculos.findFirstByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(funcionario.getId()).ifPresent(v -> {
                    v.setDataFim(java.time.LocalDateTime.now());
                    v.getRecurso().setStatus(StatusRecurso.DISPONIVEL);
                    recursos.save(v.getRecurso());
                });
                funcionario.setAtivo(false);
                funcionarios.save(funcionario);
            });
        } else if (nextProfile == Perfil.FUNCIONARIO) {
            criarOuReativarFuncionario(target, request.phone());
        }
        historico.registrar(actorEmail, "Usuários", "Usuário atualizado: " + target.getNome(), null);
        return toDto(target);
    }

    @Transactional
    public UsuarioDto alterarAtivo(Long id, boolean ativo, String actorEmail) {
        Usuario actor = buscarPorEmail(actorEmail);
        Usuario target = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        validarAlvo(actor, target);
        target.setAtivo(ativo);
        if (target.getPerfil() == Perfil.FUNCIONARIO) {
            funcionarios.findByUsuarioId(target.getId()).ifPresent(funcionario -> {
                funcionario.setAtivo(ativo);
                if (!ativo) {
                    vinculos.findFirstByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(funcionario.getId()).ifPresent(v -> {
                        v.setDataFim(java.time.LocalDateTime.now());
                        v.getRecurso().setStatus(StatusRecurso.DISPONIVEL);
                        recursos.save(v.getRecurso());
                        vinculos.save(v);
                    });
                }
                funcionarios.save(funcionario);
            });
        }
        usuarios.save(target);
        historico.registrar(actorEmail, "Usuários", "Status do usuário alterado: " + (ativo ? "Ativo" : "Inativo"), null);
        return toDto(target);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário autenticado não encontrado."));
    }

    private void validarDados(UsuarioRequest request, boolean requirePassword) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.email() == null || request.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome e e-mail são obrigatórios.");
        }
        if (!request.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um endereço de e-mail válido.");
        }
        if (request.name().trim().length() > 120 || request.email().trim().length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome ou e-mail excede o limite de caracteres permitido.");
        }
        if (request.password() != null && request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve possuir no máximo 72 bytes.");
        }
        if (request.phone() != null && request.phone().trim().length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O telefone deve possuir no máximo 30 caracteres.");
        }
        if (requirePassword && (request.password() == null || request.password().length() < 6)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma senha com pelo menos 6 caracteres.");
        }
    }

    private Perfil parsePerfil(String value) {
        try { return Perfil.valueOf(value.trim().toUpperCase()); }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Perfil inválido."); }
    }

    private void validarPermissaoCriacao(Usuario actor, Perfil perfil) {
        if (perfil == Perfil.GERENTE || (actor.getPerfil() == Perfil.ADMIN && perfil != Perfil.FUNCIONARIO)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu perfil não pode criar ou atribuir esse tipo de usuário.");
        }
        if (actor.getPerfil() == Perfil.FUNCIONARIO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Funcionários não podem gerenciar usuários.");
        }
    }

    private void validarAlvo(Usuario actor, Usuario target) {
        if (target.getPerfil() == Perfil.GERENTE || actor.getPerfil() == Perfil.FUNCIONARIO
                || (actor.getPerfil() == Perfil.ADMIN && target.getPerfil() != Perfil.FUNCIONARIO)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não possui permissão para alterar esse usuário.");
        }
    }

    private void criarOuReativarFuncionario(Usuario usuario, String telefone) {
        Funcionario funcionario = funcionarios.findByUsuarioId(usuario.getId()).orElseGet(Funcionario::new);
        funcionario.setUsuario(usuario);
        funcionario.setNome(usuario.getNome());
        funcionario.setAtivo(usuario.isAtivo());
        if (telefone != null) funcionario.setTelefone(telefone.isBlank() ? null : telefone.trim());
        funcionarios.save(funcionario);
        if (funcionario.getMatricula() == null || funcionario.getMatricula().isBlank()) {
            funcionario.setMatricula("MAT-" + String.format("%05d", funcionario.getId()));
            funcionarios.save(funcionario);
        }
    }

    private UsuarioDto toDto(Usuario usuario) {
        String telefone = usuario.getPerfil() == Perfil.FUNCIONARIO
                ? funcionarios.findByUsuarioId(usuario.getId()).map(Funcionario::getTelefone).orElse("")
                : "";
        return new UsuarioDto(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().name(), usuario.isAtivo(), telefone);
    }
}
