package gt.edu.umg.skynet.visitas.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/** Datos para planificar o reprogramar una visita. */
public record VisitaRequest(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @NotNull(message = "El tecnico es obligatorio") Long tecnicoId,
        @NotNull(message = "El tipo de visita es obligatorio") Long tipoVisitaId,
        @NotNull(message = "La fecha y hora son obligatorias") LocalDateTime fechaProgramada,
        @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres") String observaciones) {
}
