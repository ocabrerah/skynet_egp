package gt.edu.umg.skynet.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteDto(Long id, String nombre, String nit, String email, String telefono,
                         String direccion, BigDecimal latitud, BigDecimal longitud,
                         String departamento, String municipio, boolean activo) {
}
