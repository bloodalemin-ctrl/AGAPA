package com.escom.agpaa.models;

import jakarta.persistence.*;

/** Perfil docente: extiende a un usuario con rol DOCENTE (relación 1:1). */
@Entity
@Table(name = "docentes")
public class DocenteModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_docente")
    private Long idDocente;

    @OneToOne
    @JoinColumn(name = "id_usuario", nullable = false, unique = true)
    private UsuarioModel usuario;

    @ManyToOne
    @JoinColumn(name = "id_departamento")
    private DepartamentoModel departamento;

    @Column(name = "cubiculo_numero", length = 20)
    private String cubiculoNumero;

    @Column(name = "es_tiempo_completo")
    private Boolean esTiempoCompleto = true;

    /** Botón de emergencia: el docente queda "no disponible" temporalmente. */
    @Column(name = "en_emergencia")
    private Boolean enEmergencia = false;

    public Long getIdDocente() { return idDocente; }
    public void setIdDocente(Long idDocente) { this.idDocente = idDocente; }
    public UsuarioModel getUsuario() { return usuario; }
    public void setUsuario(UsuarioModel usuario) { this.usuario = usuario; }
    public DepartamentoModel getDepartamento() { return departamento; }
    public void setDepartamento(DepartamentoModel departamento) { this.departamento = departamento; }
    public String getCubiculoNumero() { return cubiculoNumero; }
    public void setCubiculoNumero(String cubiculoNumero) { this.cubiculoNumero = cubiculoNumero; }
    public Boolean getEsTiempoCompleto() { return esTiempoCompleto; }
    public void setEsTiempoCompleto(Boolean esTiempoCompleto) { this.esTiempoCompleto = esTiempoCompleto; }
    public Boolean getEnEmergencia() { return enEmergencia; }
    public void setEnEmergencia(Boolean enEmergencia) { this.enEmergencia = enEmergencia; }
}
