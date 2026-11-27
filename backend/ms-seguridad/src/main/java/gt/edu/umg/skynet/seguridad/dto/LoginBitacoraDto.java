package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.BitacoraLogin;

import java.time.LocalDateTime;

public record LoginBitacoraDto(Long id, Long usuarioId, String username, String rol, String ip,
                               LocalDateTime fechaHora, boolean exitoso, String detalle) {
    public static LoginBitacoraDto from(BitacoraLogin b) {
        return new LoginBitacoraDto(b.getId(), b.getUsuarioId(), b.getUsername(), b.getRol(),
                b.getIp(), b.getFechaHora(), b.isExitoso(), b.getDetalle());
    }
}
