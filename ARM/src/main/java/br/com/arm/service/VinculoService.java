package br.com.arm.service;

import br.com.arm.dto.ApiDtos.VinculoDto;
import br.com.arm.dto.ApiDtos.VinculoRequest;
import br.com.arm.model.*;
import br.com.arm.repository.FuncionarioRepository;
import br.com.arm.repository.RecursoRepository;
import br.com.arm.repository.OperacaoRepository;
import br.com.arm.repository.UsuarioRepository;
import br.com.arm.repository.VinculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VinculoService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final VinculoRepository vinculos;
    private final UsuarioRepository usuarios;
    private final FuncionarioRepository funcionarios;
    private final RecursoRepository recursos;
    private final OperacaoRepository operacoes;
    private final HistoricoService historico;

    public VinculoService(VinculoRepository vinculos, UsuarioRepository usuarios,
                          FuncionarioRepository funcionarios, RecursoRepository recursos,
                          OperacaoRepository operacoes, HistoricoService historico) {
        this.vinculos = vinculos;
        this.usuarios = usuarios;
        this.funcionarios = funcionarios;
        this.recursos = recursos;
        this.operacoes = operacoes;
        this.historico = historico;
    }

    @Transactional(readOnly = true)
    public List<VinculoDto> listar() {
        return vinculos.findAllByDataFimIsNullOrderByDataInicioDesc().stream().map(this::toDto).toList();
    }

    @Transactional
    public VinculoDto criar(VinculoRequest request, String actorEmail) {
        if (request == null || request.userId() == null || request.resourceId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um funcionário e um recurso.");
        }
        if (request.observacao() != null && request.observacao().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A observação deve possuir no máximo 255 caracteres.");
        }
        Usuario usuario = usuarios.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        if (usuario.getPerfil() != Perfil.FUNCIONARIO || !usuario.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A vinculação exige um funcionário ativo.");
        }
        Funcionario funcionario = funcionarios.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cadastro de funcionário não encontrado."));
        if (!funcionario.isAtivo()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Funcionário inativo.");
        Recurso recurso = recursos.findById(request.resourceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado."));
        if (operacoes.existsByRecursoIdAndStatusIn(recurso.getId(), List.of("Planejada", "Em operação"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O recurso está reservado para uma operação autônoma e não pode ser vinculado.");
        }

        var linkToResource = vinculos.findFirstByRecursoIdAndDataFimIsNullOrderByDataInicioDesc(recurso.getId());
        if (linkToResource.isPresent() && !linkToResource.get().getFuncionario().getId().equals(funcionario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse recurso já está vinculado a outro funcionário.");
        }
        var oldLink = vinculos.findFirstByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(funcionario.getId());
        if (oldLink.isPresent() && oldLink.get().getRecurso().getId().equals(recurso.getId())) {
            return toDto(oldLink.get());
        }
        oldLink.ifPresent(v -> {
            v.setDataFim(LocalDateTime.now());
            v.getRecurso().setStatus(StatusRecurso.DISPONIVEL);
            recursos.save(v.getRecurso());
            vinculos.save(v);
        });
        if (recurso.getStatus() != StatusRecurso.DISPONIVEL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O recurso não está disponível para vinculação.");
        }
        Vinculo vinculo = new Vinculo();
        vinculo.setFuncionario(funcionario);
        vinculo.setRecurso(recurso);
        vinculo.setDataInicio(LocalDateTime.now());
        vinculo.setObservacao(request.observacao());
        recurso.setStatus(StatusRecurso.EM_USO);
        recursos.save(recurso);
        vinculo = vinculos.save(vinculo);
        historico.registrar(actorEmail, recurso.getNome(), "Novo vínculo criado", funcionario.getId());
        return toDto(vinculo);
    }

    @Transactional
    public void desvincular(Long userId, String actorEmail) {
        Funcionario funcionario = funcionarios.findByUsuarioId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado."));
        Vinculo vinculo = vinculos.findFirstByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(funcionario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Não existe vínculo ativo para esse funcionário."));
        vinculo.setDataFim(LocalDateTime.now());
        Recurso recurso = vinculo.getRecurso();
        if (recurso.getStatus() == StatusRecurso.EM_USO) recurso.setStatus(StatusRecurso.DISPONIVEL);
        recursos.save(recurso);
        vinculos.save(vinculo);
        historico.registrar(actorEmail, recurso.getNome(), "Recurso desvinculado", funcionario.getId());
    }

    private VinculoDto toDto(Vinculo v) {
        return new VinculoDto(v.getId(), v.getFuncionario().getUsuario().getId(),
                v.getFuncionario().getNome(), v.getFuncionario().getUsuario().getEmail(),
                v.getRecurso().getId(), v.getRecurso().getNome(), v.getRecurso().getTipo(),
                v.getRecurso().getModelo(), v.getDataInicio().format(FORMATTER));
    }
}
