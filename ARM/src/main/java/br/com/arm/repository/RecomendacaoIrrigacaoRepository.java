package br.com.arm.repository;

import br.com.arm.model.RecomendacaoIrrigacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecomendacaoIrrigacaoRepository extends JpaRepository<RecomendacaoIrrigacao, Long> {
    List<RecomendacaoIrrigacao> findAllByOrderByIdAsc();
}
