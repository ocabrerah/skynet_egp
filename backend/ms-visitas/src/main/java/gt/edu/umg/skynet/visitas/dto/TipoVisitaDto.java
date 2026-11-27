package gt.edu.umg.skynet.visitas.dto;

import gt.edu.umg.skynet.visitas.domain.TipoVisita;

public record TipoVisitaDto(Long id, String nombre, boolean activo) {
    public static TipoVisitaDto from(TipoVisita t) {
        return new TipoVisitaDto(t.getId(), t.getNombre(), t.isActivo());
    }
}
