package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.Rol;

import java.util.Comparator;
import java.util.List;

public record RolDto(Long id, String nombre, String descripcion, boolean activo, List<String> permisos) {
    public static RolDto from(Rol r) {
        return new RolDto(r.getId(), r.getNombre(), r.getDescripcion(), r.isActivo(),
                r.getPermisos().stream().map(p -> p.getCodigo()).sorted(Comparator.naturalOrder()).toList());
    }
}
