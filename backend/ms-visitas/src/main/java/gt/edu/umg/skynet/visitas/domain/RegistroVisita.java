package gt.edu.umg.skynet.visitas.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Marcaciones de ingreso y egreso con geolocalizacion (vis.registro_visita). */
@Entity
@Table(name = "registro_visita", schema = "vis")
public class RegistroVisita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visita_id", nullable = false, unique = true)
    private Long visitaId;

    @Column(name = "ingreso_fecha_hora")
    private LocalDateTime ingresoFechaHora;

    @Column(name = "ingreso_lat", precision = 9, scale = 6)
    private BigDecimal ingresoLat;

    @Column(name = "ingreso_lng", precision = 9, scale = 6)
    private BigDecimal ingresoLng;

    @Column(name = "egreso_fecha_hora")
    private LocalDateTime egresoFechaHora;

    @Column(name = "egreso_lat", precision = 9, scale = 6)
    private BigDecimal egresoLat;

    @Column(name = "egreso_lng", precision = 9, scale = 6)
    private BigDecimal egresoLng;

    @Column(columnDefinition = "TEXT")
    private String comentario;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVisitaId() { return visitaId; }
    public void setVisitaId(Long visitaId) { this.visitaId = visitaId; }
    public LocalDateTime getIngresoFechaHora() { return ingresoFechaHora; }
    public void setIngresoFechaHora(LocalDateTime ingresoFechaHora) { this.ingresoFechaHora = ingresoFechaHora; }
    public BigDecimal getIngresoLat() { return ingresoLat; }
    public void setIngresoLat(BigDecimal ingresoLat) { this.ingresoLat = ingresoLat; }
    public BigDecimal getIngresoLng() { return ingresoLng; }
    public void setIngresoLng(BigDecimal ingresoLng) { this.ingresoLng = ingresoLng; }
    public LocalDateTime getEgresoFechaHora() { return egresoFechaHora; }
    public void setEgresoFechaHora(LocalDateTime egresoFechaHora) { this.egresoFechaHora = egresoFechaHora; }
    public BigDecimal getEgresoLat() { return egresoLat; }
    public void setEgresoLat(BigDecimal egresoLat) { this.egresoLat = egresoLat; }
    public BigDecimal getEgresoLng() { return egresoLng; }
    public void setEgresoLng(BigDecimal egresoLng) { this.egresoLng = egresoLng; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
