package com.poseidon.aquagest.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "manillas")
public class Manilla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_manilla")
    private Long idManilla;

    @Column(name = "codigo_qr", unique = true, nullable = false, length = 50)
    private String codigoQr;

    @Column(name = "saldo_disponible", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String estado = "DISPONIBLE";

    @Column(name = "fecha_activacion")
    private LocalDateTime fechaActivacion;

    @ManyToOne
    @JoinColumn(name = "id_usuario_titular")
    private Usuario usuarioTitular;

    public Long getIdManilla() { return idManilla; }
    public void setIdManilla(Long idManilla) { this.idManilla = idManilla; }
    public String getCodigoQr() { return codigoQr; }
    public void setCodigoQr(String codigoQr) { this.codigoQr = codigoQr; }
    public BigDecimal getSaldoDisponible() { return saldoDisponible; }
    public void setSaldoDisponible(BigDecimal saldoDisponible) { this.saldoDisponible = saldoDisponible; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaActivacion() { return fechaActivacion; }
    public void setFechaActivacion(LocalDateTime fechaActivacion) { this.fechaActivacion = fechaActivacion; }
    public Usuario getUsuarioTitular() { return usuarioTitular; }
    public void setUsuarioTitular(Usuario usuarioTitular) { this.usuarioTitular = usuarioTitular; }
}
