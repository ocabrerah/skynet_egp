package gt.edu.umg.skynet.clientes.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ClienteRequest(
        @NotBlank(message = "El nombre o razon social es obligatorio") @Size(max = 150) String nombreRazonSocial,
        @NotBlank(message = "El NIT es obligatorio")
        @Pattern(regexp = "^(CF|[0-9]{4,10}-?[0-9kK])$", message = "El NIT no tiene un formato valido (ej. 1234567-8 o CF)")
        String nit,
        @Size(max = 250) String direccion,
        @Pattern(regexp = "^[0-9+()\\-\\s]{8,25}$", message = "El telefono no tiene un formato valido") String telefono,
        @Email(message = "Correo invalido") @Size(max = 120) String email,
        @NotNull(message = "La latitud es obligatoria")
        @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90")
        @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90")
        BigDecimal latitud,
        @NotNull(message = "La longitud es obligatoria")
        @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180")
        @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180")
        BigDecimal longitud,
        @NotNull(message = "El tipo de cliente es obligatorio") Long tipoClienteId,
        @Size(max = 60) String departamento,
        @Size(max = 60) String municipio,
        Boolean activo
) {}
