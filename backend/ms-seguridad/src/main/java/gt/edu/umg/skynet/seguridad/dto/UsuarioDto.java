package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.Usuario;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record UsuarioDto(
        Long id,
        String nombre,
        String username,
        String email,
        String rol,
        Long rolId,
        Long supervisorId,
        boolean activo,
        boolean debeCambiarPassword,
        LocalDateTime fechaCreacion,
        LocalDateTime ultimoAcceso,
        List<String> permisos
) {
    public static UsuarioDto from(Usuario u) {
        List<String> permisos = u.getRol().getPermisos().stream()
                .map(p -> p.getCodigo())
                .sorted(Comparator.naturalOrder())
                .toList();
        return new UsuarioDto(u.getId(), u.getNombre(), u.getUsername(), u.getEmail(),
                u.getRol().getNombre(), u.getRol().getId(), u.getSupervisorId(),
                u.isActivo(), u.isDebeCambiarPassword(), u.getFechaCreacion(), u.getUltimoAcceso(), permisos);
    }
}
