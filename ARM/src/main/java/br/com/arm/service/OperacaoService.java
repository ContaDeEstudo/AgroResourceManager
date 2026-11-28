package br.com.arm.service;

import br.com.arm.dto.ApiDtos.OperacaoDto;
import br.com.arm.dto.ApiDtos.OperacaoRequest;
import br.com.arm.model.Operacao;
import br.com.arm.model.Recurso;
import br.com.arm.model.StatusRecurso;
import br.com.arm.repository.OperacaoRepository;
import br.com.arm.repository.RecursoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperacaoService {
    private final OperacaoRepository operacoes;
    private final RecursoRepository recursos;
    private final HistoricoService historico;

    public OperacaoService(OperacaoRepository operacoes, RecursoRepository recursos,
                           HistoricoService historico) {
        this.operacoes = operacoes;
        this.recursos = recursos;
        this.historico = historico;
    }

    @Transactional(readOnly = true)
    public List<OperacaoDto> listar() {
        return operacoes.findAllByOrderByIdAsc().stream().map(this::toDto).toList();
    }

    @Transactional
    public OperacaoDto criar(OperacaoRequest request, String actorEmail) {
        if (request == null || request.resourceId() == null
                || vazio(request.task()) || vazio(request.field()) || vazio(request.route())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Selecione um veículo e informe atividade, talhão e rota.");
        }
        validarTamanho(request);
        Recurso recurso = recursos.findById(request.resourceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado."));
        if (!recurso.getTipo().matches("(?i).*(autônomo|autonomo|robô|robo|drone).*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A operação exige um veículo autônomo, robô ou drone cadastrado.");
        }
        if (recurso.getStatus() != StatusRecurso.DISPONIVEL
                || operacoes.existsByRecursoIdAndStatusIn(recurso.getId(), List.of("Planejada", "Em operação"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O veículo precisa estar disponível e sem outra operação pendente.");
        }

        Operacao operacao = new Operacao();
        operacao.setRecurso(recurso);
        operacao.setAtividade(request.task().trim());
        operacao.setTalhao(request.field().trim());
        operacao.setRota(request.route().trim());
        operacao.setModo(vazio(request.mode()) ? "Autônomo" : request.mode().trim());
        operacao.setStatus("Planejada");
        operacao.setProgresso(0);
        operacao = operacoes.save(operacao);
        historico.registrar(actorEmail, recurso.getNome(), "Operação planejada: " + operacao.getAtividade(), null);
        return toDto(operacao);
    }

    @Transactional
    public OperacaoDto iniciar(Long id, String actorEmail) {
        Operacao operacao = buscar(id);
        if (!"Planejada".equals(operacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Somente operações planejadas podem ser iniciadas.");
        }
        if (operacao.getRecurso().getStatus() != StatusRecurso.DISPONIVEL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O veículo não está mais disponível para iniciar esta operação.");
        }
        operacao.setStatus("Em operação");
        operacao.setProgresso(18);
        operacao.setIniciadaEm(LocalDateTime.now());
        operacao.getRecurso().setStatus(StatusRecurso.EM_USO);
        recursos.save(operacao.getRecurso());
        operacao = operacoes.save(operacao);
        historico.registrar(actorEmail, operacao.getRecurso().getNome(),
                "Operação iniciada: " + operacao.getAtividade(), null);
        return toDto(operacao);
    }

    @Transactional
    public OperacaoDto concluir(Long id, String actorEmail) {
        Operacao operacao = buscar(id);
        if (!"Em operação".equals(operacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Somente operações em andamento podem ser concluídas.");
        }
        operacao.setStatus("Concluída");
        operacao.setProgresso(100);
        operacao.setConcluidaEm(LocalDateTime.now());
        operacao.getRecurso().setStatus(StatusRecurso.DISPONIVEL);
        recursos.save(operacao.getRecurso());
        operacao = operacoes.save(operacao);
        historico.registrar(actorEmail, operacao.getRecurso().getNome(),
                "Operação concluída: " + operacao.getAtividade(), null);
        return toDto(operacao);
    }

    private Operacao buscar(Long id) {
        return operacoes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Operação não encontrada."));
    }

    private OperacaoDto toDto(Operacao operacao) {
        return new OperacaoDto(operacao.getId(), "OP-" + String.format("%03d", operacao.getId()),
                operacao.getRecurso().getNome(), operacao.getAtividade(), operacao.getTalhao(),
                operacao.getRota(), operacao.getModo(), operacao.getStatus(), operacao.getProgresso());
    }

    private boolean vazio(String value) { return value == null || value.isBlank(); }

    private void validarTamanho(OperacaoRequest request) {
        if (request.task().trim().length() > 120 || request.field().trim().length() > 80
                || request.route().trim().length() > 80
                || (!vazio(request.mode()) && request.mode().trim().length() > 20)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Um ou mais campos da operação excedem o limite de caracteres permitido.");
        }
    }
}
