package com.poseidon.aquagest.controller;

import com.poseidon.aquagest.model.Rol;
import com.poseidon.aquagest.model.Usuario;
import com.poseidon.aquagest.repository.AtraccionRepository;
import com.poseidon.aquagest.repository.PlanPasadiaRepository;
import com.poseidon.aquagest.repository.RolRepository;
import com.poseidon.aquagest.repository.UsuarioRepository;
import com.poseidon.aquagest.util.PasswordPolicy;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private static final int MINUTOS_VIGENCIA = 30;

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final AtraccionRepository atraccionRepo;
    private final PlanPasadiaRepository planRepo;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /** URL pública de la app (ej. https://poseidon.com). Vacío = se deduce de la petición. */
    @Value("${aquagest.base-url:}")
    private String baseUrl;

    /** Solo para desarrollo: si el correo falla, muestra el enlace en pantalla (únicamente desde localhost). */
    @Value("${aquagest.recuperacion.mostrar-enlace-dev:false}")
    private boolean mostrarEnlaceDev;

    @Value("${spring.mail.username:}")
    private String remitente;

    public AuthController(UsuarioRepository usuarioRepo, RolRepository rolRepo,
                          AtraccionRepository atraccionRepo, PlanPasadiaRepository planRepo,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.atraccionRepo = atraccionRepo;
        this.planRepo = planRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Páginas públicas ----------

    /** Página de aterrizaje. */
    @GetMapping("/")
    public String landing(Model model) {
        model.addAttribute("atracciones", atraccionRepo.findAll());
        model.addAttribute("planes", planRepo.findByActivoTrue());
        return "landing";
    }

    @GetMapping("/cartelera")
    public String cartelera(Model model) {
        model.addAttribute("atracciones", atraccionRepo.findAll());
        model.addAttribute("planes", planRepo.findByActivoTrue());
        return "cartelera";
    }

    // ---------- Login / registro ----------

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/inicio";
        }
        return "login";
    }

    @GetMapping("/inicio")
    public String redirigirSegunRol(Authentication auth) {
        String rol = auth.getAuthorities().iterator().next().getAuthority();
        return switch (rol) {
            case "ROLE_ADMIN" -> "redirect:/admin/dashboard";
            case "ROLE_TAQUILLERO" -> "redirect:/taquilla";
            case "ROLE_OPERADOR" -> "redirect:/operador";
            case "ROLE_CAJERO_POS" -> "redirect:/pos";
            default -> "redirect:/visitante/reservas";
        };
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    @Transactional
    public String procesarRegistro(@RequestParam String nombreCompleto,
                                   @RequestParam String correo,
                                   @RequestParam String password,
                                   @RequestParam(required = false) String confirmacion,
                                   RedirectAttributes flash) {
        // Se reciben los campos de forma explícita (no @ModelAttribute) para que nadie
        // pueda inyectar idUsuario, rol o activo desde el formulario.
        String nombre = nombreCompleto.trim();
        String email = correo.trim().toLowerCase();
        flash.addFlashAttribute("nombreCompleto", nombre);
        flash.addFlashAttribute("correo", email);

        if (nombre.isEmpty() || nombre.length() > 120 || email.length() > 120) {
            flash.addFlashAttribute("error", "Revisa tu nombre y correo.");
            return "redirect:/registro";
        }
        String errorClave = PasswordPolicy.validar(password, confirmacion);
        if (errorClave != null) {
            flash.addFlashAttribute("error", errorClave);
            return "redirect:/registro";
        }
        if (usuarioRepo.existsByCorreo(email)) {
            flash.addFlashAttribute("error", "El correo ya se encuentra registrado en AquaGest.");
            return "redirect:/registro";
        }
        Rol rolVisitante = rolRepo.findByNombreRol("VISITANTE")
                .orElseThrow(() -> new IllegalStateException("Rol VISITANTE no configurado"));

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombre);
        usuario.setCorreo(email);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol(rolVisitante);
        usuario.setActivo(true);
        usuarioRepo.save(usuario);
        flash.addFlashAttribute("exito", "Registro exitoso. Ahora puedes iniciar sesión.");
        return "redirect:/login";
    }

    // ---------- Recuperación de contraseña ----------

    @GetMapping("/recuperar")
    public String mostrarRecuperar() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    @Transactional
    public String procesarRecuperar(@RequestParam String correo,
                                    HttpServletRequest request,
                                    RedirectAttributes flash) {
        // Siempre la misma respuesta, exista o no el correo (evita enumerar usuarios).
        flash.addFlashAttribute("enviado", true);
        flash.addFlashAttribute("correoEnviado", correo.trim());

        Optional<Usuario> opt = usuarioRepo.findByCorreo(correo.trim().toLowerCase());
        if (opt.isEmpty() || !Boolean.TRUE.equals(opt.get().getActivo())) {
            return "redirect:/recuperar";
        }
        Usuario u = opt.get();

        // Anti-spam: si ya se generó un enlace hace menos de 1 minuto, no se genera otro.
        if (u.getTokenExpiracion() != null
                && u.getTokenExpiracion().isAfter(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA - 1))) {
            return "redirect:/recuperar";
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        u.setTokenRecuperacion(PasswordPolicy.hashToken(token)); // en BD solo se guarda el hash
        u.setTokenExpiracion(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        usuarioRepo.save(u);

        String enlace = urlBase(request) + "/restablecer?token=" + token;
        boolean enviado = enviarCorreo(u, enlace);

        if (!enviado) {
            log.warn("No se pudo enviar el correo de recuperación a {}. Enlace (solo consola): {}", u.getCorreo(), enlace);
            if (mostrarEnlaceDev && esLocal(request)) {
                flash.addFlashAttribute("enlaceDev", enlace);
            }
        }
        return "redirect:/recuperar";
    }

    @GetMapping("/restablecer")
    public String mostrarRestablecer(@RequestParam(required = false) String token,
                                     Model model, RedirectAttributes flash) {
        if (buscarUsuarioPorToken(token).isEmpty()) {
            flash.addFlashAttribute("error", "El enlace de recuperación es inválido o ha expirado. Solicita uno nuevo.");
            return "redirect:/recuperar";
        }
        model.addAttribute("token", token);
        return "restablecer";
    }

    @PostMapping("/restablecer")
    @Transactional
    public String procesarRestablecer(@RequestParam String token,
                                      @RequestParam String nuevaPassword,
                                      @RequestParam(required = false) String confirmacion,
                                      RedirectAttributes flash) {
        Optional<Usuario> opt = buscarUsuarioPorToken(token);
        if (opt.isEmpty()) {
            flash.addFlashAttribute("error", "El enlace de recuperación es inválido o ha expirado. Solicita uno nuevo.");
            return "redirect:/recuperar";
        }
        String errorClave = PasswordPolicy.validar(nuevaPassword, confirmacion);
        if (errorClave != null) {
            flash.addFlashAttribute("error", errorClave);
            flash.addAttribute("token", token);
            return "redirect:/restablecer";
        }
        Usuario u = opt.get();
        u.setPasswordHash(passwordEncoder.encode(nuevaPassword));
        u.setTokenRecuperacion(null); // el enlace es de un solo uso
        u.setTokenExpiracion(null);
        usuarioRepo.save(u);
        flash.addFlashAttribute("exito", "Contraseña actualizada correctamente. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    // ---------- Auxiliares ----------

    private Optional<Usuario> buscarUsuarioPorToken(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return usuarioRepo.findByTokenRecuperacion(PasswordPolicy.hashToken(token))
                .filter(u -> u.getTokenExpiracion() != null && u.getTokenExpiracion().isAfter(LocalDateTime.now()));
    }

    private boolean enviarCorreo(Usuario u, String enlace) {
        if (mailSender == null) {
            log.error("JavaMailSender no está disponible: revisa spring.mail.host/username/password en application.properties");
            return false;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            if (remitente != null && !remitente.isBlank() && !remitente.startsWith("tu_")) {
                msg.setFrom(remitente);
            }
            msg.setTo(u.getCorreo());
            msg.setSubject("AquaGest - Recuperación de contraseña");
            msg.setText("Hola " + u.getNombreCompleto() + ",\n\n"
                    + "Recibimos una solicitud para restablecer tu contraseña en Poseidón Splash Resort.\n"
                    + "Usa este enlace (válido por " + MINUTOS_VIGENCIA + " minutos, un solo uso):\n\n"
                    + enlace + "\n\n"
                    + "Si no fuiste tú, ignora este mensaje: tu contraseña no cambiará.");
            mailSender.send(msg);
            return true;
        } catch (Exception e) {
            log.error("Fallo al enviar el correo de recuperación a {}", u.getCorreo(), e);
            return false;
        }
    }

    private String urlBase(HttpServletRequest request) {
        if (baseUrl != null && !baseUrl.isBlank()) {
            return baseUrl.replaceAll("/+$", "");
        }
        return ServletUriComponentsBuilder.fromContextPath(request).build().toUriString();
    }

    private boolean esLocal(HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip);
    }
}
