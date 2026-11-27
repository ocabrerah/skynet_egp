package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.Usuario;

public record UsuarioResumenDto(Long id, String nombre, String username, String email, String rol, boolean activo) {
    public static UsuarioResumenDto from(Usuario u) {
        return new UsuarioResumenDto(u.getId(), u.getNombre(), u.getUsername(), u.getEmail(),
                u.getRol().getNombre(), u.isActivo());
    }
}
