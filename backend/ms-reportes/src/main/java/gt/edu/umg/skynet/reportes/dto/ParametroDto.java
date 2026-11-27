package gt.edu.umg.skynet.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ParametroDto(Long id, String clave, String valor, String descripcion, Object actualizadoEn) {
}
