package gt.edu.umg.skynet.seguridad.dto;

import gt.edu.umg.skynet.seguridad.domain.ParametroSistema;

import java.time.LocalDateTime;

public record ParametroDto(Long id, String clave, String valor, String descripcion, LocalDateTime actualizadoEn) {
    public static ParametroDto from(ParametroSistema p) {
        return new ParametroDto(p.getId(), p.getClave(), p.getValor(), p.getDescripcion(), p.getActualizadoEn());
    }
}
