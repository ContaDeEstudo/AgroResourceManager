package br.com.arm.repository;

import br.com.arm.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    long countByAtivoTrue();
    Optional<Funcionario> findByUsuarioId(Long usuarioId);
    Optional<Funcionario> findByUsuarioEmailIgnoreCase(String email);
}
