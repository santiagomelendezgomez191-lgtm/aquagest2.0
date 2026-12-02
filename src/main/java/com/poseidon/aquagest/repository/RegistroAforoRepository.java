package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.Atraccion;
import com.poseidon.aquagest.model.RegistroAforo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface RegistroAforoRepository extends JpaRepository<RegistroAforo, Long> {
    @Query("SELECT COUNT(r) FROM RegistroAforo r WHERE r.atraccion = :atraccion AND r.fechaHoraIngreso >= :desde")
    long contarIngresosUltimaHora(@Param("atraccion") Atraccion atraccion, @Param("desde") LocalDateTime desde);
}
