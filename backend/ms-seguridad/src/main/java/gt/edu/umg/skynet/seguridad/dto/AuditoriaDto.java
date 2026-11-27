package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.BitacoraAuditoria;

import java.time.LocalDateTime;

public record AuditoriaDto(Long id, Long usuarioId, String usuario, String accion, String entidad,
                           Long entidadId, String detalle, LocalDateTime fechaHora, String ip) {
    public static AuditoriaDto from(BitacoraAuditoria b) {
        return new AuditoriaDto(b.getId(), b.getUsuarioId(), b.getUsuarioNombre(), b.getAccion(),
                b.getEntidad(), b.getEntidadId(), b.getDetalle(), b.getFechaHora(), b.getIp());
    }
}
