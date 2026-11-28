package br.com.arm.repository;

import br.com.arm.model.Talhao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TalhaoRepository extends JpaRepository<Talhao, Long> {
    Optional<Talhao> findByNomeIgnoreCase(String nome);
}
