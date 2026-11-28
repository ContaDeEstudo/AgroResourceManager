package br.com.arm.repository;

import br.com.arm.model.PrevisaoClimatica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrevisaoClimaticaRepository extends JpaRepository<PrevisaoClimatica, Long> {
    List<PrevisaoClimatica> findAllByOrderByOrdemAsc();
}
