package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo invalido") @Size(max = 120) String email,
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "^[a-zA-Z0-9._-]{4,50}$", message = "El usuario debe tener 4 a 50 caracteres alfanumericos")
        String username,
        @NotNull(message = "El rol es obligatorio") Long rolId,
        Long supervisorId,
        @Size(max = 72) String password,
        Boolean activo
) {}
