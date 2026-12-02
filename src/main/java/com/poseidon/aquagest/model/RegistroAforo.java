package com.poseidon.aquagest.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_aforo")
public class RegistroAforo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aforo")
    private Long idAforo;

    @Column(name = "fecha_hora_ingreso", nullable = false)
    private LocalDateTime fechaHoraIngreso = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "id_atraccion", nullable = false)
    private Atraccion atraccion;

    @ManyToOne
    @JoinColumn(name = "id_manilla", nullable = false)
    private Manilla manilla;

    @ManyToOne
    @JoinColumn(name = "id_operador", nullable = false)
    private Usuario operador;

    public Long getIdAforo() { return idAforo; }
    public void setIdAforo(Long idAforo) { this.idAforo = idAforo; }
    public LocalDateTime getFechaHoraIngreso() { return fechaHoraIngreso; }
    public void setFechaHoraIngreso(LocalDateTime fechaHoraIngreso) { this.fechaHoraIngreso = fechaHoraIngreso; }
    public Atraccion getAtraccion() { return atraccion; }
    public void setAtraccion(Atraccion atraccion) { this.atraccion = atraccion; }
    public Manilla getManilla() { return manilla; }
    public void setManilla(Manilla manilla) { this.manilla = manilla; }
    public Usuario getOperador() { return operador; }
    public void setOperador(Usuario operador) { this.operador = operador; }
}
