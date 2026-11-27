package gt.edu.umg.skynet.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.List;

/** Copia de la visita que publica ms-visitas por el canal interno. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record VisitaDto(Long id, Long clienteId, String clienteNombre, String clienteDireccion,
                        String clienteTelefono, String clienteEmail, Double clienteLatitud, Double clienteLongitud,
                        Long tecnicoId, String tecnicoNombre, Long supervisorId,
                        Long tipoVisitaId, String tipoVisita, Long estadoId, String estado,
                        LocalDateTime fechaProgramada, String observaciones, LocalDateTime fechaCreacion,
                        RegistroDto registro, boolean reporteGenerado, boolean reporteEnviado,
                        String motivoCancelacion, List<EvidenciaDto> evidencias) {
}
