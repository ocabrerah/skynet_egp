package gt.edu.umg.skynet.visitas.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Resumen del tablero de control (REQ-050). */
public record DashboardDto(LocalDate desde, LocalDate hasta, long totalVisitas, long pendientes,
                           long enCurso, long finalizadas, long canceladas, long visitasHoy,
                           long visitasMes, long clientesActivos, long tecnicosActivos,
                           double cumplimiento, double promedioMinutos,
                           List<DiaDto> porDia, List<TecnicoDto> porTecnico, List<EstadoDto> porEstado,
                           List<MapaDto> mapa) {

    public record DiaDto(LocalDate fecha, long total, long finalizadas) {
    }

    public record TecnicoDto(Long tecnicoId, String nombre, long total, long finalizadas, long pendientes) {
    }

    public record EstadoDto(String estado, long total) {
    }

    public record MapaDto(Long id, String cliente, String direccion, Double latitud, Double longitud,
                          String estado, String tecnico, LocalDateTime fechaProgramada) {
    }
}
