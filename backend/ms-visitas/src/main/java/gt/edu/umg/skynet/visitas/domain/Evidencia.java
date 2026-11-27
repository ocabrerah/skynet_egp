package gt.edu.umg.skynet.visitas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Evidencia fotografica, archivo, URL o comentario de una visita. */
@Entity
@Table(name = "evidencia", schema = "vis")
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visita_id", nullable = false)
    private Long visitaId;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(name = "url_o_comentario", columnDefinition = "TEXT")
    private String urlOComentario;

    @Column(name = "nombre_archivo", length = 200)
    private String nombreArchivo;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @PrePersist
    void alCrear() {
        if (fechaHora == null) {
            fechaHora = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVisitaId() { return visitaId; }
    public void setVisitaId(Long visitaId) { this.visitaId = visitaId; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getUrlOComentario() { return urlOComentario; }
    public void setUrlOComentario(String urlOComentario) { this.urlOComentario = urlOComentario; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}
