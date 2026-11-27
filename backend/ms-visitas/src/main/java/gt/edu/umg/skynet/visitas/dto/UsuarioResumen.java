package gt.edu.umg.skynet.visitas.dto;

/** Vista reducida del usuario que entrega ms-seguridad. */
public record UsuarioResumen(Long id, String nombre, String username, String email, String rol, boolean activo) {
}
