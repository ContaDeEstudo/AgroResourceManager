package br.com.arm.repository;

import br.com.arm.model.Operacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface OperacaoRepository extends JpaRepository<Operacao, Long> {
    List<Operacao> findAllByOrderByIdAsc();
    boolean existsByRecursoIdAndStatusIn(Long recursoId, List<String> statuses);
}
