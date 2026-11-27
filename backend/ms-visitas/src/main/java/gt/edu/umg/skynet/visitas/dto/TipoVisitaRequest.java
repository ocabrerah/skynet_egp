package gt.edu.umg.skynet.visitas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoVisitaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "Maximo 60 caracteres") String nombre,
        Boolean activo) {
}
