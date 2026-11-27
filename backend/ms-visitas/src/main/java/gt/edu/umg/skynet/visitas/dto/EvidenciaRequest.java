package gt.edu.umg.skynet.visitas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Evidencia por comentario o enlace (las fotos se cargan como archivo). */
public record EvidenciaRequest(
        @NotBlank(message = "El tipo de evidencia es obligatorio")
        @Pattern(regexp = "COMENTARIO|URL", message = "El tipo debe ser COMENTARIO o URL") String tipo,
        @NotBlank(message = "El contenido de la evidencia es obligatorio")
        @Size(max = 2000, message = "Maximo 2000 caracteres") String urlOComentario) {
}
