package gt.edu.umg.skynet.reportes.dto;

/** Resultado del envio de un reporte por correo. */
public record EnvioResultado(boolean enviado, boolean simulado, String destinatario, String detalle) {
}
