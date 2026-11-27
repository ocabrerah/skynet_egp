package gt.edu.umg.skynet.clientes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoClienteRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 60) String nombre,
        Boolean activo
) {}
