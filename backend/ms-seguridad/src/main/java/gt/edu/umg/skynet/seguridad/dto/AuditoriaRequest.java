package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuditoriaRequest(
        Long usuarioId,
        @Size(max = 120) String usuarioNombre,
        @NotBlank @Size(max = 30) String accion,
        @NotBlank @Size(max = 50) String entidad,
        Long entidadId,
        @Size(max = 2000) String detalle,
        @Size(max = 45) String ip
) {}
