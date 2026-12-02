package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @Query("SELECT u FROM Usuario u WHERE u.correo = :correo")
    Optional<Usuario> findByCorreo(@Param("correo") String correo);

    @Query("SELECT u FROM Usuario u WHERE u.tokenRecuperacion = :token")
    Optional<Usuario> findByTokenRecuperacion(@Param("token") String token);

    boolean existsByCorreo(String correo);
}
