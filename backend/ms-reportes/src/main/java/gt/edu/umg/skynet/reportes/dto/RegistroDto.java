package gt.edu.umg.skynet.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RegistroDto(LocalDateTime ingresoFechaHora, BigDecimal ingresoLat, BigDecimal ingresoLng,
                          LocalDateTime egresoFechaHora, BigDecimal egresoLat, BigDecimal egresoLng,
                          String comentario, Long duracionMinutos) {
}
