package gt.edu.umg.skynet.visitas.domain;

import jakarta.persistence.*;

/** Estados posibles de una visita (vis.estado_visita). */
@Entity
@Table(name = "estado_visita", schema = "vis")
public class EstadoVisita {

    public static final long PENDIENTE = 1L;
    public static final long EN_CURSO = 2L;
    public static final long FINALIZADA = 3L;
    public static final long CANCELADA = 4L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
