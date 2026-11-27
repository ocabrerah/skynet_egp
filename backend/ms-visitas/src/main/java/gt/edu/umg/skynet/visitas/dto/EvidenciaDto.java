package gt.edu.umg.skynet.visitas.dto;

import gt.edu.umg.skynet.visitas.domain.Evidencia;

import java.time.LocalDateTime;

public record EvidenciaDto(Long id, String tipo, String urlOComentario, String nombreArchivo,
                           LocalDateTime fechaHora) {

    public static EvidenciaDto from(Evidencia e) {
        return new EvidenciaDto(e.getId(), e.getTipo(), e.getUrlOComentario(), e.getNombreArchivo(),
                e.getFechaHora());
    }
}
