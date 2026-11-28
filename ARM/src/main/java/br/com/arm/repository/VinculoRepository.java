package br.com.arm.repository;

import br.com.arm.model.Vinculo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VinculoRepository extends JpaRepository<Vinculo, Long> {
    List<Vinculo> findAllByDataFimIsNullOrderByDataInicioDesc();
    List<Vinculo> findByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(Long funcionarioId);
    Optional<Vinculo> findFirstByFuncionarioIdAndDataFimIsNullOrderByDataInicioDesc(Long funcionarioId);
    Optional<Vinculo> findFirstByRecursoIdAndDataFimIsNullOrderByDataInicioDesc(Long recursoId);
}
