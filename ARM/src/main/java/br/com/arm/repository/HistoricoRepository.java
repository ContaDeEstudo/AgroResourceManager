package br.com.arm.repository;

import br.com.arm.model.Historico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoricoRepository extends JpaRepository<Historico, Long> {
    List<Historico> findTop300ByOrderByDataHoraDesc();
    List<Historico> findTop300ByFuncionarioIdOrderByDataHoraDesc(Long funcionarioId);
}
