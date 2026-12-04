package com.escom.agpaa.models;

import jakarta.persistence.*;

@Entity
@Table(name = "docentes")
public class DocenteModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocente;

    @OneToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private UsuarioModel usuario;

    @Column(name = "id_departamento")
    private Integer idDepartamento = 1;

    @Column(name = "cubiculo_numero")
    private String cubiculoNumero;

    @Column(name = "es_tiempo_completo")
    private Boolean esTiempoCompleto = true;

    // Getters y Setters
    public Long getIdDocente() { return idDocente; }
    public void setIdDocente(Long idDocente) { this.idDocente = idDocente; }
    public UsuarioModel getUsuario() { return usuario; }
    public void setUsuario(UsuarioModel usuario) { this.usuario = usuario; }
    public Integer getIdDepartamento() { return idDepartamento; }
    public void setIdDepartamento(Integer idDepartamento) { this.idDepartamento = idDepartamento; }
    public String getCubiculoNumero() { return cubiculoNumero; }
    public void setCubiculoNumero(String cubiculoNumero) { this.cubiculoNumero = cubiculoNumero; }
    public Boolean getEsTiempoCompleto() { return esTiempoCompleto; }
    public void setEsTiempoCompleto(Boolean esTiempoCompleto) { this.esTiempoCompleto = esTiempoCompleto; }
}