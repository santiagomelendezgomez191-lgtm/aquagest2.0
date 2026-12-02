package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.Reserva;
import com.poseidon.aquagest.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByUsuarioOrderByFechaVisitaDesc(Usuario usuario);
    Optional<Reserva> findByCodigoReserva(String codigoReserva);
}
