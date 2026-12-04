package com.escom.agpaa.models;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "citas_asesoria")
public class CitaAsesoriaModel {

    public enum EstadoCita {
        PENDIENTE,
        ACEPTADA,
        EN_CURSO,
        CONCLUIDA,
        RECHAZADA,
        CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Long idCita;

    @ManyToOne
    @JoinColumn(name = "id_alumno", nullable = false)
    private UsuarioModel alumno;

    @ManyToOne
    @JoinColumn(name = "id_docente", nullable = false)
    private DocenteModel docente;

    @Column(name = "materia_tema", nullable = false, columnDefinition = "TEXT")
    private String materiaTema;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @Column(name = "duracion_minutos")
    private Integer duracionMinutos = 30;

    @Column(name = "modalidad")
    private String modalidad = "PRESENCIAL";

    @Column(name = "enlace_reunion")
    private String enlaceReunion;

    @Column(name = "checkin_alumno")
    private Boolean checkinAlumno = false;

    @Column(name = "checkin_docente")
    private Boolean checkinDocente = false;

    @Column(name = "bitacora_acuerdos", columnDefinition = "TEXT")
    private String bitacoraAcuerdos;

    @Column(name = "bitacora_observaciones", columnDefinition = "TEXT")
    private String bitacoraObservaciones;

    @Column(name = "asistio_alumno")
    private Boolean asistioAlumno;

    public CitaAsesoriaModel() {}

    // Getters y Setters
    public Long getIdCita() { return idCita; }
    public void setIdCita(Long idCita) { this.idCita = idCita; }

    public UsuarioModel getAlumno() { return alumno; }
    public void setAlumno(UsuarioModel alumno) { this.alumno = alumno; }

    public DocenteModel getDocente() { return docente; }
    public void setDocente(DocenteModel docente) { this.docente = docente; }

    public String getMateriaTema() { return materiaTema; }
    public void setMateriaTema(String materiaTema) { this.materiaTema = materiaTema; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }

    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public String getEnlaceReunion() { return enlaceReunion; }
    public void setEnlaceReunion(String enlaceReunion) { this.enlaceReunion = enlaceReunion; }

    public Boolean getCheckinAlumno() { return checkinAlumno; }
    public void setCheckinAlumno(Boolean checkinAlumno) { this.checkinAlumno = checkinAlumno; }

    public Boolean getCheckinDocente() { return checkinDocente; }
    public void setCheckinDocente(Boolean checkinDocente) { this.checkinDocente = checkinDocente; }

    public String getBitacoraAcuerdos() { return bitacoraAcuerdos; }
    public void setBitacoraAcuerdos(String bitacoraAcuerdos) { this.bitacoraAcuerdos = bitacoraAcuerdos; }

    public String getBitacoraObservaciones() { return bitacoraObservaciones; }
    public void setBitacoraObservaciones(String bitacoraObservaciones) { this.bitacoraObservaciones = bitacoraObservaciones; }

    public Boolean getAsistioAlumno() { return asistioAlumno; }
    public void setAsistioAlumno(Boolean asistioAlumno) { this.asistioAlumno = asistioAlumno; }
}