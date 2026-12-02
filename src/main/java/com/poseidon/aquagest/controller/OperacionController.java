package com.poseidon.aquagest.controller;

import com.poseidon.aquagest.model.*;
import com.poseidon.aquagest.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Controller
public class OperacionController {

    private final ReservaRepository reservaRepo;
    private final PlanPasadiaRepository planRepo;
    private final UsuarioRepository usuarioRepo;
    private final ManillaRepository manillaRepo;
    private final AtraccionRepository atraccionRepo;
    private final RegistroAforoRepository aforoRepo;
    private final ConsumoPosRepository consumoRepo;

    public OperacionController(ReservaRepository reservaRepo, PlanPasadiaRepository planRepo,
                               UsuarioRepository usuarioRepo, ManillaRepository manillaRepo,
                               AtraccionRepository atraccionRepo, RegistroAforoRepository aforoRepo,
                               ConsumoPosRepository consumoRepo) {
        this.reservaRepo = reservaRepo;
        this.planRepo = planRepo;
        this.usuarioRepo = usuarioRepo;
        this.manillaRepo = manillaRepo;
        this.atraccionRepo = atraccionRepo;
        this.aforoRepo = aforoRepo;
        this.consumoRepo = consumoRepo;
    }

    // --- VISITANTE: RESERVAS (SDD-11, SDD-12) ---
    @GetMapping("/visitante/reservas")
    public String misReservas(Authentication auth, Model model) {
        Usuario visitante = usuarioRepo.findByCorreo(auth.getName()).orElseThrow();
        model.addAttribute("reservas", reservaRepo.findByUsuarioOrderByFechaVisitaDesc(visitante));
        model.addAttribute("planes", planRepo.findByActivoTrue());
        return "visitante/reservas";
    }

    @PostMapping("/visitante/reservas/crear")
    @Transactional
    public String crearReserva(@RequestParam Long idPlan,
                               @RequestParam LocalDate fechaVisita,
                               @RequestParam Integer cantidadPersonas,
                               Authentication auth,
                               RedirectAttributes flash) {
        if (!fechaVisita.isAfter(LocalDate.now())) {
            flash.addFlashAttribute("error", "La fecha de visita debe ser futura.");
            return "redirect:/visitante/reservas";
        }
        Usuario visitante = usuarioRepo.findByCorreo(auth.getName()).orElseThrow();
        PlanPasadia plan = planRepo.findById(idPlan).orElseThrow();
        BigDecimal factorIva = BigDecimal.ONE.add(plan.getPorcentajeIva().divide(new BigDecimal("100")));
        BigDecimal total = plan.getPrecioBase().multiply(factorIva).multiply(new BigDecimal(cantidadPersonas));

        Reserva r = new Reserva();
        r.setCodigoReserva("RES-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        r.setFechaVisita(fechaVisita);
        r.setCantidadPersonas(cantidadPersonas);
        r.setTotalEstimado(total);
        r.setEstado("PENDIENTE");
        r.setUsuario(visitante);
        r.setPlan(plan);
        reservaRepo.save(r);

        flash.addFlashAttribute("exito", "Reserva creada con código: " + r.getCodigoReserva());
        return "redirect:/visitante/reservas";
    }

    // --- TAQUILLA: MANILLAS Y RESERVAS (SDD-13, SDD-14, SDD-15, SDD-29) ---
    @GetMapping("/taquilla")
    public String panelTaquilla(Model model) {
        model.addAttribute("reservas", reservaRepo.findAll());
        model.addAttribute("manillasDisponibles", manillaRepo.findByEstado("DISPONIBLE"));
        model.addAttribute("manillasActivas", manillaRepo.findByEstado("ACTIVA"));
        return "taquilla/panel";
    }

    @PostMapping("/taquilla/activar-manilla")
    @Transactional
    public String activarManilla(@RequestParam String codigoQr,
                                 @RequestParam BigDecimal recargaInicial,
                                 @RequestParam(required = false) String codigoReserva,
                                 RedirectAttributes flash) {
        Manilla m = manillaRepo.findByCodigoQr(codigoQr).orElse(null);
        if (m == null || !"DISPONIBLE".equals(m.getEstado())) {
            flash.addFlashAttribute("error", "Manilla no disponible.");
            return "redirect:/taquilla";
        }
        if (codigoReserva != null && !codigoReserva.isBlank()) {
            reservaRepo.findByCodigoReserva(codigoReserva).ifPresent(res -> {
                res.setEstado("CONFIRMADA");
                reservaRepo.save(res);
                m.setUsuarioTitular(res.getUsuario());
            });
        }
        m.setEstado("ACTIVA");
        m.setFechaActivacion(LocalDateTime.now());
        m.setSaldoDisponible(recargaInicial != null ? recargaInicial : BigDecimal.ZERO);
        manillaRepo.save(m);
        flash.addFlashAttribute("exito", "Manilla " + codigoQr + " activada con saldo $" + m.getSaldoDisponible());
        return "redirect:/taquilla";
    }

    @PostMapping("/taquilla/recargar")
    @Transactional
    public String recargarManilla(@RequestParam String codigoQr,
                                  @RequestParam BigDecimal monto,
                                  RedirectAttributes flash) {
        Manilla m = manillaRepo.findByCodigoQr(codigoQr).orElse(null);
        if (m == null || !"ACTIVA".equals(m.getEstado())) {
            flash.addFlashAttribute("error", "La manilla no está activa.");
            return "redirect:/taquilla";
        }
        m.setSaldoDisponible(m.getSaldoDisponible().add(monto));
        manillaRepo.save(m);
        flash.addFlashAttribute("exito", "Recarga exitosa. Nuevo saldo: $" + m.getSaldoDisponible());
        return "redirect:/taquilla";
    }

    @PostMapping("/taquilla/liquidar")
    @Transactional
    public String liquidarManilla(@RequestParam String codigoQr, RedirectAttributes flash) {
        Manilla m = manillaRepo.findByCodigoQr(codigoQr).orElse(null);
        if (m == null || !"ACTIVA".equals(m.getEstado())) {
            flash.addFlashAttribute("error", "Manilla inválida.");
            return "redirect:/taquilla";
        }
        BigDecimal devuelto = m.getSaldoDisponible();
        m.setSaldoDisponible(BigDecimal.ZERO);
        m.setEstado("DISPONIBLE");
        m.setUsuarioTitular(null);
        m.setFechaActivacion(null);
        manillaRepo.save(m);
        flash.addFlashAttribute("exito", "Manilla " + codigoQr + " liberada. Saldo devuelto al visitante: $" + devuelto);
        return "redirect:/taquilla";
    }

    // --- OPERADOR DE ATRACCIONES: CONTROL DE AFORO (SDD-16, SDD-17) ---
    @GetMapping("/operador")
    public String panelOperador(Model model) {
        model.addAttribute("atracciones", atraccionRepo.findAll());
        model.addAttribute("ultimosIngresos", aforoRepo.findAll());
        return "operador/panel";
    }

    @PostMapping("/operador/ingreso")
    @Transactional
    public String registrarIngreso(@RequestParam Long idAtraccion,
                                   @RequestParam String codigoQr,
                                   Authentication auth,
                                   RedirectAttributes flash) {
        Atraccion atraccion = atraccionRepo.findById(idAtraccion).orElseThrow();
        if (!"ACTIVO".equals(atraccion.getEstado())) {
            flash.addFlashAttribute("error", "La atracción está en estado: " + atraccion.getEstado());
            return "redirect:/operador";
        }
        Manilla m = manillaRepo.findByCodigoQr(codigoQr).orElse(null);
        if (m == null || !"ACTIVA".equals(m.getEstado())) {
            flash.addFlashAttribute("error", "Manilla inactiva o inexistente.");
            return "redirect:/operador";
        }
        long ocupacionHora = aforoRepo.contarIngresosUltimaHora(atraccion, LocalDateTime.now().minusHours(1));
        if (ocupacionHora >= atraccion.getCapacidadHora()) {
            flash.addFlashAttribute("error", "CUPO LLENO (100%): " + atraccion.getNombre() + " alcanzó su capacidad por hora (" + atraccion.getCapacidadHora() + ").");
            return "redirect:/operador";
        }
        Usuario operador = usuarioRepo.findByCorreo(auth.getName()).orElseThrow();
        RegistroAforo reg = new RegistroAforo();
        reg.setAtraccion(atraccion);
        reg.setManilla(m);
        reg.setOperador(operador);
        aforoRepo.save(reg);
        flash.addFlashAttribute("exito", "Ingreso registrado en " + atraccion.getNombre() + " (" + (ocupacionHora + 1) + "/" + atraccion.getCapacidadHora() + ")");
        return "redirect:/operador";
    }

    // --- CAJERO POS: CONSUMOS Y ALQUILERES (SDD-18, SDD-19, SDD-20) ---
    @GetMapping("/pos")
    public String panelPos(Model model) {
        model.addAttribute("consumos", consumoRepo.findAll());
        return "pos/panel";
    }

    @PostMapping("/pos/cobrar")
    @Transactional
    public String cobrarPos(@RequestParam String codigoQr,
                            @RequestParam String concepto,
                            @RequestParam String tipo,
                            @RequestParam Integer cantidad,
                            @RequestParam BigDecimal valorTotal,
                            Authentication auth,
                            RedirectAttributes flash) {
        Manilla m = manillaRepo.findByCodigoQr(codigoQr).orElse(null);
        if (m == null || !"ACTIVA".equals(m.getEstado())) {
            flash.addFlashAttribute("error", "Manilla inactiva o no encontrada.");
            return "redirect:/pos";
        }
        if (m.getSaldoDisponible().compareTo(valorTotal) < 0) {
            BigDecimal faltante = valorTotal.subtract(m.getSaldoDisponible());
            flash.addFlashAttribute("error", "Saldo insuficiente. Disponible: $" + m.getSaldoDisponible() + " | Faltante: $" + faltante);
            return "redirect:/pos";
        }
        Usuario cajero = usuarioRepo.findByCorreo(auth.getName()).orElseThrow();
        m.setSaldoDisponible(m.getSaldoDisponible().subtract(valorTotal));
        manillaRepo.save(m);

        ConsumoPos c = new ConsumoPos();
        c.setConcepto(concepto);
        c.setTipo(tipo);
        c.setCantidad(cantidad);
        c.setValorTotal(valorTotal);
        c.setEstadoDevolucion("ALIMENTO".equals(tipo) ? "NO_APLICA" : "PRESTADO");
        c.setManilla(m);
        c.setCajero(cajero);
        consumoRepo.save(c);

        flash.addFlashAttribute("exito", "Cobro realizado. Nuevo saldo en manilla " + codigoQr + ": $" + m.getSaldoDisponible());
        return "redirect:/pos";
    }
}
