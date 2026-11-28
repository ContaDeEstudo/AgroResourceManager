package br.com.arm.service;

import br.com.arm.dto.ApiDtos.HistoricoDto;
import br.com.arm.model.Funcionario;
import br.com.arm.model.Historico;
import br.com.arm.model.Usuario;
import br.com.arm.repository.FuncionarioRepository;
import br.com.arm.repository.HistoricoRepository;
import br.com.arm.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class HistoricoService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final HistoricoRepository historicos;
    private final UsuarioRepository usuarios;
    private final FuncionarioRepository funcionarios;

    public HistoricoService(HistoricoRepository historicos, UsuarioRepository usuarios,
                            FuncionarioRepository funcionarios) {
        this.historicos = historicos;
        this.usuarios = usuarios;
        this.funcionarios = funcionarios;
    }

    @Transactional
    public HistoricoDto registrar(String actorEmail, String item, String action, Long funcionarioId) {
        if (item == null || item.isBlank() || action == null || action.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o item e a ação do histórico.");
        }
        Usuario actor = usuarios.findByEmailIgnoreCase(actorEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida."));
        Historico historico = new Historico();
        historico.setUsuario(actor);
        historico.setItem(limitar(item.trim(), 120));
        historico.setAcao(limitar(action.trim(), 255));
        if (funcionarioId != null) {
            Funcionario funcionario = funcionarios.findById(funcionarioId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado."));
            historico.setFuncionario(funcionario);
        }
        historico = historicos.save(historico);
        return new HistoricoDto(historico.getDataHora().format(FORMATTER), actor.getNome(),
                historico.getItem(), historico.getAcao());
    }

    @Transactional(readOnly = true)
    public List<HistoricoDto> listarGeral() {
        return historicos.findTop300ByOrderByDataHoraDesc().stream()
                .map(h -> new HistoricoDto(h.getDataHora().format(FORMATTER), h.getUsuario().getNome(),
                        h.getItem(), h.getAcao()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoDto> listarDoFuncionario(String email) {
        Funcionario funcionario = funcionarios.findByUsuarioEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cadastro de funcionário não encontrado."));
        return historicos.findTop300ByFuncionarioIdOrderByDataHoraDesc(funcionario.getId()).stream()
                .map(h -> new HistoricoDto(h.getDataHora().format(FORMATTER), funcionario.getNome(),
                        h.getItem(), h.getAcao()))
                .toList();
    }

    private String limitar(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
