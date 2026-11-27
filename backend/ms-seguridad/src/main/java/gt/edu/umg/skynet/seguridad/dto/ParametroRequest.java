package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ParametroRequest(@NotNull(message = "El valor es obligatorio") @Size(max = 5000) String valor) {}
