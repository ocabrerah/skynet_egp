package gt.edu.umg.skynet.visitas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Coordenadas GPS capturadas por el navegador del tecnico. */
public record MarcacionRequest(
        @DecimalMin(value = "-90.0", message = "Latitud invalida")
        @DecimalMax(value = "90.0", message = "Latitud invalida") BigDecimal latitud,
        @DecimalMin(value = "-180.0", message = "Longitud invalida")
        @DecimalMax(value = "180.0", message = "Longitud invalida") BigDecimal longitud,
        @Size(max = 1000, message = "El comentario no puede superar 1000 caracteres") String comentario) {
}
