package com.poseidon.aquagest.config;

import com.poseidon.aquagest.model.*;
import com.poseidon.aquagest.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RolRepository rolRepo,
                               UsuarioRepository usuarioRepo,
                               AtraccionRepository atraccionRepo,
                               PlanPasadiaRepository planRepo,
                               ManillaRepository manillaRepo,
                               PasswordEncoder encoder) {
        return args -> {
            if (rolRepo.count() == 0) {
                Rol adminRol = rolRepo.save(new Rol("ADMIN", "Administrador General"));
                Rol taqRol = rolRepo.save(new Rol("TAQUILLERO", "Taquillero / Recepcionista"));
                Rol opeRol = rolRepo.save(new Rol("OPERADOR", "Operador de Atracciones"));
                Rol posRol = rolRepo.save(new Rol("CAJERO_POS", "Cajero Punto de Venta"));
                Rol visRol = rolRepo.save(new Rol("VISITANTE", "Visitante / Cliente"));

                crearUsuario(usuarioRepo, encoder, "Administrador Poseidón", "admin@poseidon.com", "Admin123*", adminRol);
                crearUsuario(usuarioRepo, encoder, "Taquillero Principal", "taquilla@poseidon.com", "Taquilla123*", taqRol);
                crearUsuario(usuarioRepo, encoder, "Operador Kraken", "operador@poseidon.com", "Operador123*", opeRol);
                crearUsuario(usuarioRepo, encoder, "Cajero POS Olimpo", "pos@poseidon.com", "Pos123*", posRol);
                crearUsuario(usuarioRepo, encoder, "Santiago Visitante", "visitante@poseidon.com", "Visitante123*", visRol);
            }

            if (atraccionRepo.count() == 0) {
                Atraccion a1 = new Atraccion();
                a1.setNombre("Tobogán Kraken");
                a1.setDescripcion("Tobogán de caída libre de 22 metros con curvas extremas.");
                a1.setCapacidadHora(60);
                a1.setEstaturaMinima(1.40);
                a1.setEstado("ACTIVO");
                atraccionRepo.save(a1);

                Atraccion a2 = new Atraccion();
                a2.setNombre("Río Lento Neptuno");
                a2.setDescripcion("Recorrido relajante en flotador alrededor del parque.");
                a2.setCapacidadHora(120);
                a2.setEstaturaMinima(1.00);
                a2.setEstado("ACTIVO");
                atraccionRepo.save(a2);

                Atraccion a3 = new Atraccion();
                a3.setNombre("Piscina Tsunami");
                a3.setDescripcion("Piscina gigante con olas artificiales cada 20 minutos.");
                a3.setCapacidadHora(200);
                a3.setEstaturaMinima(1.10);
                a3.setEstado("ACTIVO");
                atraccionRepo.save(a3);

                Atraccion a4 = new Atraccion();
                a4.setNombre("Isla Pirata");
                a4.setDescripcion("Zona interactiva infantil con baldes de agua y mini toboganes.");
                a4.setCapacidadHora(80);
                a4.setEstaturaMinima(0.80);
                a4.setEstado("ACTIVO");
                atraccionRepo.save(a4);
            }

            if (planRepo.count() == 0) {
                PlanPasadia p1 = new PlanPasadia();
                p1.setNombrePlan("Pasadía Tritón");
                p1.setDescripcion("Acceso ilimitado a todas las atracciones + almuerzo típico.");
                p1.setPrecioBase(new BigDecimal("95000"));
                p1.setPorcentajeIva(new BigDecimal("19.00"));
                planRepo.save(p1);

                PlanPasadia p2 = new PlanPasadia();
                p2.setNombrePlan("Entrada General Olimpo");
                p2.setDescripcion("Ingreso general al parque y uso de piscinas y toboganes.");
                p2.setPrecioBase(new BigDecimal("65000"));
                p2.setPorcentajeIva(new BigDecimal("19.00"));
                planRepo.save(p2);

                PlanPasadia p3 = new PlanPasadia();
                p3.setNombrePlan("Pasadía Infantil");
                p3.setDescripcion("Tarifa especial para niños entre 0.80 m y 1.30 m.");
                p3.setPrecioBase(new BigDecimal("45000"));
                p3.setPorcentajeIva(new BigDecimal("19.00"));
                planRepo.save(p3);
            }

            if (manillaRepo.count() == 0) {
                for (int i = 1001; i <= 1020; i++) {
                    Manilla m = new Manilla();
                    m.setCodigoQr("M-" + i);
                    m.setSaldoDisponible(BigDecimal.ZERO);
                    m.setEstado("DISPONIBLE");
                    manillaRepo.save(m);
                }
            }
        };
    }

    private void crearUsuario(UsuarioRepository repo, PasswordEncoder encoder, String nombre, String correo, String pass, Rol rol) {
        Usuario u = new Usuario();
        u.setNombreCompleto(nombre);
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(pass));
        u.setActivo(true);
        u.setRol(rol);
        repo.save(u);
    }
}
