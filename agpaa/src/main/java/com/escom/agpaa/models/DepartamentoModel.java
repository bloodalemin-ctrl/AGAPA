package com.escom.agpaa.models;

import jakarta.persistence.*;

/** Catálogo de departamentos académicos de ESCOM. */
@Entity
@Table(name = "departamentos")
public class DepartamentoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_departamento")
    private Integer idDepartamento;

    @Column(name = "nombre", nullable = false, unique = true, length = 120)
    private String nombre;

    public DepartamentoModel() {}

    public Integer getIdDepartamento() { return idDepartamento; }
    public void setIdDepartamento(Integer idDepartamento) { this.idDepartamento = idDepartamento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
