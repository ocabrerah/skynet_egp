package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.Permiso;

public record PermisoDto(Long id, String codigo, String descripcion) {
    public static PermisoDto from(Permiso p) {
        return new PermisoDto(p.getId(), p.getCodigo(), p.getDescripcion());
    }
}
