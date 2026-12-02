package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.Manilla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ManillaRepository extends JpaRepository<Manilla, Long> {
    Optional<Manilla> findByCodigoQr(String codigoQr);
    List<Manilla> findByEstado(String estado);
}
