package com.poseidon.aquagest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "atracciones")
public class Atraccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atraccion")
    private Long idAtraccion;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(name = "capacidad_hora", nullable = false)
    private Integer capacidadHora;

    @Column(name = "estatura_minima", nullable = false)
    private Double estaturaMinima;

    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO";

    public Long getIdAtraccion() { return idAtraccion; }
    public void setIdAtraccion(Long idAtraccion) { this.idAtraccion = idAtraccion; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCapacidadHora() { return capacidadHora; }
    public void setCapacidadHora(Integer capacidadHora) { this.capacidadHora = capacidadHora; }
    public Double getEstaturaMinima() { return estaturaMinima; }
    public void setEstaturaMinima(Double estaturaMinima) { this.estaturaMinima = estaturaMinima; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
