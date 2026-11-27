package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordRequest(
        @NotBlank(message = "La contrasena actual es obligatoria") @Size(max = 72) String actual,
        @NotBlank(message = "La nueva contrasena es obligatoria") @Size(max = 72) String nueva
) {}
