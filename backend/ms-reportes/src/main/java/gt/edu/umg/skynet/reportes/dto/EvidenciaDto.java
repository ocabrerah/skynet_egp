package gt.edu.umg.skynet.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EvidenciaDto(Long id, String tipo, String urlOComentario, String nombreArchivo,
                           LocalDateTime fechaHora) {
}
