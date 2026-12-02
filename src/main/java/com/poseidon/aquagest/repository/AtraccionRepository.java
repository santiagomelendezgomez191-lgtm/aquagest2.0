package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.Atraccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AtraccionRepository extends JpaRepository<Atraccion, Long> {
    List<Atraccion> findByEstado(String estado);
}
