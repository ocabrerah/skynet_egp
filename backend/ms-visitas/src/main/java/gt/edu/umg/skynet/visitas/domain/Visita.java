package gt.edu.umg.skynet.visitas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Visita tecnica planificada (vis.visita).
 * El cliente y el tecnico viven en otros microservicios: aqui solo se
 * guardan sus identificadores (RNF-05, bajo acoplamiento).
 */
@Entity
@Table(name = "visita", schema = "vis")
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "tecnico_id", nullable = false)
    private Long tecnicoId;

    @Column(name = "supervisor_id")
    private Long supervisorId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "tipo_visita_id", nullable = false)
    private TipoVisita tipoVisita;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "estado_id", nullable = false)
    private EstadoVisita estado;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDateTime fechaProgramada;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "reporte_generado", nullable = false)
    private boolean reporteGenerado;

    @Column(name = "reporte_enviado", nullable = false)
    private boolean reporteEnviado;

    @Column(name = "reporte_fecha")
    private LocalDateTime reporteFecha;

    @Column(name = "motivo_cancelacion", length = 250)
    private String motivoCancelacion;

    @PrePersist
    void alCrear() {
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaCreacion == null) {
            fechaCreacion = ahora;
        }
        fechaActualizacion = ahora;
        if (estado == null) {
            estado = new EstadoVisita();
            estado.setId(EstadoVisita.PENDIENTE);
        }
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }
    public TipoVisita getTipoVisita() { return tipoVisita; }
    public void setTipoVisita(TipoVisita tipoVisita) { this.tipoVisita = tipoVisita; }
    public EstadoVisita getEstado() { return estado; }
    public void setEstado(EstadoVisita estado) { this.estado = estado; }
    public LocalDateTime getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDateTime fechaProgramada) { this.fechaProgramada = fechaProgramada; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
    public boolean isReporteGenerado() { return reporteGenerado; }
    public void setReporteGenerado(boolean reporteGenerado) { this.reporteGenerado = reporteGenerado; }
    public boolean isReporteEnviado() { return reporteEnviado; }
    public void setReporteEnviado(boolean reporteEnviado) { this.reporteEnviado = reporteEnviado; }
    public LocalDateTime getReporteFecha() { return reporteFecha; }
    public void setReporteFecha(LocalDateTime reporteFecha) { this.reporteFecha = reporteFecha; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public void setMotivoCancelacion(String motivoCancelacion) { this.motivoCancelacion = motivoCancelacion; }
}
