package gt.edu.umg.skynet.visitas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** RN-06: toda cancelacion exige un motivo. */
public record CancelarRequest(
        @NotBlank(message = "El motivo de cancelacion es obligatorio")
        @Size(max = 250, message = "El motivo no puede superar 250 caracteres") String motivo) {
}
