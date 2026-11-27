package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "La nueva contrasena es obligatoria") @Size(max = 72) String nueva,
        Boolean forzarCambio
) {}
