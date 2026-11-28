package br.com.arm.service;

import br.com.arm.dto.ApiDtos.RecursoDto;
import br.com.arm.dto.ApiDtos.RecursoRequest;
import br.com.arm.model.*;
import br.com.arm.repository.RecursoRepository;
import br.com.arm.repository.FuncionarioRepository;
import br.com.arm.repository.UsuarioRepository;
import br.com.arm.repository.VinculoRepository;
import br.com.arm.repository.OperacaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecursoService {
    private final RecursoRepository recursos;
    private final UsuarioRepository usuarios;
    private final FuncionarioRepository funcionarios;
    private final VinculoRepository vinculos;
    private final OperacaoRepository operacoes;
    private final HistoricoService historico;

    public RecursoService(RecursoRepository recursos, UsuarioRepository usuarios,
                          FuncionarioRepository funcionarios, VinculoRepository vinculos,
                          OperacaoRepository operacoes, HistoricoService historico) {
        this.recursos = recursos;
        this.usuarios = usuarios;
        this.funcionarios = funcionarios;
        this.vinculos = vinculos;
        this.operacoes = operacoes;
        this.historico = historico;
    }

    @Transactional(readOnly = true)
    public List<RecursoDto> listar(String actorEmail) {
        Usuario actor = usuarios.findByEmailIgnoreCase(actorEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida."));
        if (actor.getPerfil() == Perfil.FUNCIONARIO) {
            Funcionario funcionario = funcionarios.findByUsuarioId(actor.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cadastro de funcionário não encontrado."));
            return vinculos.findByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(funcionario.getId()).stream()
                    .map(Vinculo::getRecurso).distinct().map(this::toDto).toList();
        }
        return recursos.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public RecursoDto criar(RecursoRequest request, String actorEmail) {
        validar(request);
        validarPatrimonioUnico(request.pat(), null);
        Recurso recurso = new Recurso();
        aplicar(recurso, request);
        if (recurso.getStatus() == StatusRecurso.EM_USO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O status Em uso é definido por uma vinculação.");
        }
        recurso = recursos.save(recurso);
        historico.registrar(actorEmail, recurso.getNome(), "Recurso cadastrado", null);
        return toDto(recurso);
    }

    @Transactional
    public RecursoDto atualizar(Long id, RecursoRequest request, String actorEmail) {
        validar(request);
        Recurso recurso = recursos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado."));
        validarSemOperacaoAtiva(recurso);
        validarPatrimonioUnico(request.pat(), id);
        StatusRecurso newStatus = StatusRecurso.fromDisplay(request.status());
        if (newStatus == StatusRecurso.EM_USO && recurso.getStatus() != StatusRecurso.EM_USO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O status Em uso é definido por uma vinculação.");
        }
        if (newStatus != StatusRecurso.EM_USO) encerrarVinculoAtivo(recurso);
        aplicar(recurso, request);
        recurso = recursos.save(recurso);
        historico.registrar(actorEmail, recurso.getNome(), "Dados do recurso atualizados", null);
        return toDto(recurso);
    }

    @Transactional
    public RecursoDto alterarStatus(Long id, String displayStatus, String actorEmail) {
        if (displayStatus == null || displayStatus.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o novo status do recurso.");
        }
        Recurso recurso = recursos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado."));
        validarSemOperacaoAtiva(recurso);
        StatusRecurso status = StatusRecurso.fromDisplay(displayStatus);
        if (status == StatusRecurso.EM_USO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vincule o recurso a um funcionário para colocá-lo Em uso.");
        }
        encerrarVinculoAtivo(recurso);
        recurso.setStatus(status);
        recurso = recursos.save(recurso);
        historico.registrar(actorEmail, recurso.getNome(), "Status alterado para " + status.toDisplay(), null);
        return toDto(recurso);
    }

    @Transactional(readOnly = true)
    public Recurso buscar(Long id) {
        return recursos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado."));
    }

    private void validarSemOperacaoAtiva(Recurso recurso) {
        if (operacoes.existsByRecursoIdAndStatusIn(recurso.getId(), List.of("Planejada", "Em operação"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O recurso está reservado ou em operação e não pode ser alterado neste momento.");
        }
    }

    private void encerrarVinculoAtivo(Recurso recurso) {
        vinculos.findFirstByRecursoIdAndDataFimIsNullOrderByDataInicioDesc(recurso.getId()).ifPresent(v -> {
            v.setDataFim(LocalDateTime.now());
            vinculos.save(v);
        });
    }


    private void validarPatrimonioUnico(String patrimonio, Long recursoAtualId) {
        if (patrimonio == null || patrimonio.isBlank() || patrimonio.equals("—")) return;
        recursos.findByPatrimonioIgnoreCase(patrimonio.trim()).ifPresent(existente -> {
            if (recursoAtualId == null || !existente.getId().equals(recursoAtualId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um recurso com esse patrimônio.");
            }
        });
    }

    private void validar(RecursoRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.type() == null || request.type().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome e tipo do recurso são obrigatórios.");
        }
        if (request.status() == null || request.status().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O status do recurso é obrigatório.");
        }
        if (request.name().trim().length() > 120 || request.type().trim().length() > 60
                || length(request.model()) > 80 || length(request.manufacturer()) > 80
                || length(request.pat()) > 50 || length(request.sensor()) > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Um ou mais campos do recurso excedem o limite de caracteres permitido.");
        }
    }

    private void aplicar(Recurso recurso, RecursoRequest request) {
        recurso.setNome(request.name().trim());
        recurso.setTipo(request.type().trim());
        recurso.setModelo(vazioComoNull(request.model()));
        recurso.setFabricante(vazioComoNull(request.manufacturer()));
        recurso.setPatrimonio(vazioComoNull(request.pat()));
        if (request.sensor() != null) recurso.setSensorId(vazioComoNull(request.sensor()));
        recurso.setStatus(StatusRecurso.fromDisplay(request.status()));
    }

    private int length(String value) { return value == null ? 0 : value.trim().length(); }

    private String vazioComoNull(String value) {
        return value == null || value.isBlank() || value.equals("—") ? null : value.trim();
    }

    private RecursoDto toDto(Recurso recurso) {
        String responsavel = vinculos.findFirstByRecursoIdAndDataFimIsNullOrderByDataInicioDesc(recurso.getId())
                .map(v -> v.getFuncionario().getNome()).orElse("—");
        return new RecursoDto(recurso.getId(), recurso.getNome(), recurso.getTipo(),
                recurso.getModelo() == null ? "—" : recurso.getModelo(),
                recurso.getFabricante() == null ? "—" : recurso.getFabricante(),
                recurso.getPatrimonio() == null ? "—" : recurso.getPatrimonio(),
                recurso.getStatus().toDisplay(), responsavel,
                recurso.getSensorId() == null ? "—" : recurso.getSensorId());
    }
}
