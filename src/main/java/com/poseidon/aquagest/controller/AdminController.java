package com.poseidon.aquagest.controller;

import com.poseidon.aquagest.model.*;
import com.poseidon.aquagest.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final AtraccionRepository atraccionRepo;
    private final PlanPasadiaRepository planRepo;
    private final ReservaRepository reservaRepo;
    private final ManillaRepository manillaRepo;
    private final ConsumoPosRepository consumoRepo;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UsuarioRepository usuarioRepo, RolRepository rolRepo,
                           AtraccionRepository atraccionRepo, PlanPasadiaRepository planRepo,
                           ReservaRepository reservaRepo, ManillaRepository manillaRepo,
                           ConsumoPosRepository consumoRepo, PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.atraccionRepo = atraccionRepo;
        this.planRepo = planRepo;
        this.reservaRepo = reservaRepo;
        this.manillaRepo = manillaRepo;
        this.consumoRepo = consumoRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsuarios", usuarioRepo.count());
        model.addAttribute("totalReservas", reservaRepo.count());
        model.addAttribute("manillasActivas", manillaRepo.findByEstado("ACTIVA").size());
        model.addAttribute("totalConsumosPos", consumoRepo.sumarTotalConsumos());
        model.addAttribute("atracciones", atraccionRepo.findAll());
        return "admin/dashboard";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioRepo.findAll());
        model.addAttribute("roles", rolRepo.findAll());
        model.addAttribute("nuevoUsuario", new Usuario());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/guardar")
    @Transactional
    public String guardarUsuario(@ModelAttribute Usuario usuario,
                                 @RequestParam Long idRol,
                                 @RequestParam(required = false) String password,
                                 RedirectAttributes flash) {
        Rol rol = rolRepo.findById(idRol).orElseThrow();
        if (usuario.getIdUsuario() != null) {
            Usuario existente = usuarioRepo.findById(usuario.getIdUsuario()).orElseThrow();
            existente.setNombreCompleto(usuario.getNombreCompleto());
            existente.setCorreo(usuario.getCorreo());
            existente.setRol(rol);
            existente.setActivo(usuario.getActivo() != null ? usuario.getActivo() : true);
            if (password != null && !password.isBlank()) {
                existente.setPasswordHash(passwordEncoder.encode(password));
            }
            usuarioRepo.save(existente);
        } else {
            if (usuarioRepo.existsByCorreo(usuario.getCorreo())) {
                flash.addFlashAttribute("error", "Correo duplicado.");
                return "redirect:/admin/usuarios";
            }
            usuario.setRol(rol);
            usuario.setPasswordHash(passwordEncoder.encode(password != null && !password.isBlank() ? password : "Temporal123*"));
            usuario.setActivo(true);
            usuarioRepo.save(usuario);
        }
        flash.addFlashAttribute("exito", "Usuario guardado en PostgreSQL/MySQL.");
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/atracciones")
    public String listarAtracciones(Model model) {
        model.addAttribute("atracciones", atraccionRepo.findAll());
        model.addAttribute("nuevaAtraccion", new Atraccion());
        return "admin/atracciones";
    }

    @PostMapping("/atracciones/guardar")
    @Transactional
    public String guardarAtraccion(@ModelAttribute Atraccion atraccion, RedirectAttributes flash) {
        atraccionRepo.save(atraccion);
        flash.addFlashAttribute("exito", "Atracción actualizada correctamente.");
        return "redirect:/admin/atracciones";
    }

    @GetMapping("/planes")
    public String listarPlanes(Model model) {
        model.addAttribute("planes", planRepo.findAll());
        model.addAttribute("nuevoPlan", new PlanPasadia());
        return "admin/planes";
    }

    @PostMapping("/planes/guardar")
    @Transactional
    public String guardarPlan(@ModelAttribute PlanPasadia plan, RedirectAttributes flash) {
        planRepo.save(plan);
        flash.addFlashAttribute("exito", "Plan de pasadía guardado.");
        return "redirect:/admin/planes";
    }
}
