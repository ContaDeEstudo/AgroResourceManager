package br.com.arm.repository;

import br.com.arm.model.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, String> {
    List<Sensor> findAllByOrderByIdAsc();
}
