package gt.edu.umg.skynet.clientes.security;

/**
 * Datos del usuario autenticado que viajan en el SecurityContext.
 */
public record UsuarioPrincipal(Long id, String username, String nombre, String rol) {
}
