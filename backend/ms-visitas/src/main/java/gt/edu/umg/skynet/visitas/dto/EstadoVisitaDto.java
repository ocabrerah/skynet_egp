package gt.edu.umg.skynet.visitas.dto;

import gt.edu.umg.skynet.visitas.domain.EstadoVisita;

public record EstadoVisitaDto(Long id, String nombre) {
    public static EstadoVisitaDto from(EstadoVisita e) {
        return new EstadoVisitaDto(e.getId(), e.getNombre());
    }
}
