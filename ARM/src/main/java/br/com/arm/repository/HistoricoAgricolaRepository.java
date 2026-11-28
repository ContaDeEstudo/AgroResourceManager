package br.com.arm.repository;

import br.com.arm.model.HistoricoAgricola;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoricoAgricolaRepository extends JpaRepository<HistoricoAgricola, Long> {
    List<HistoricoAgricola> findTop100ByOrderByDataHoraDesc();
}
