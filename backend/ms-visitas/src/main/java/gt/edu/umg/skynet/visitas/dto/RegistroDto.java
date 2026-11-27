package gt.edu.umg.skynet.visitas.dto;

import gt.edu.umg.skynet.visitas.domain.RegistroVisita;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

/** Marcaciones de ingreso/egreso y duracion calculada en minutos. */
public record RegistroDto(LocalDateTime ingresoFechaHora, BigDecimal ingresoLat, BigDecimal ingresoLng,
                          LocalDateTime egresoFechaHora, BigDecimal egresoLat, BigDecimal egresoLng,
                          String comentario, Long duracionMinutos) {

    public static RegistroDto from(RegistroVisita r) {
        if (r == null) {
            return null;
        }
        Long minutos = null;
        if (r.getIngresoFechaHora() != null && r.getEgresoFechaHora() != null) {
            minutos = Duration.between(r.getIngresoFechaHora(), r.getEgresoFechaHora()).toMinutes();
        }
        return new RegistroDto(r.getIngresoFechaHora(), r.getIngresoLat(), r.getIngresoLng(),
                r.getEgresoFechaHora(), r.getEgresoLat(), r.getEgresoLng(), r.getComentario(), minutos);
    }
}
