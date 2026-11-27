package gt.edu.umg.skynet.visitas.client;

public record AuditoriaRequest(Long usuarioId, String usuarioNombre, String accion, String entidad,
                               Long entidadId, String detalle, String ip) {
}
