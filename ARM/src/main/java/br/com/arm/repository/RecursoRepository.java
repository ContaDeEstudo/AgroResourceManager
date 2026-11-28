package br.com.arm.repository;

import br.com.arm.model.Recurso;
import br.com.arm.model.StatusRecurso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecursoRepository extends JpaRepository<Recurso, Long> {
    long countByStatus(StatusRecurso status);
    boolean existsByPatrimonioIgnoreCase(String patrimonio);
    Optional<Recurso> findByPatrimonioIgnoreCase(String patrimonio);
    Optional<Recurso> findByNomeIgnoreCase(String nome);
}
