package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.client.ClienteClient;
import gt.edu.umg.skynet.visitas.client.UsuarioClient;
import gt.edu.umg.skynet.visitas.domain.EstadoVisita;
import gt.edu.umg.skynet.visitas.domain.RegistroVisita;
import gt.edu.umg.skynet.visitas.domain.Visita;
import gt.edu.umg.skynet.visitas.dto.ClienteResumen;
import gt.edu.umg.skynet.visitas.dto.DashboardDto;
import gt.edu.umg.skynet.visitas.dto.UsuarioResumen;
import gt.edu.umg.skynet.visitas.repo.RegistroVisitaRepository;
import gt.edu.umg.skynet.visitas.repo.VisitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Indicadores del tablero de control (REQ-050). */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final VisitaRepository visitaRepository;
    private final RegistroVisitaRepository registroRepository;
    private final ClienteClient clienteClient;
    private final UsuarioClient usuarioClient;

    public DashboardService(VisitaRepository visitaRepository, RegistroVisitaRepository registroRepository,
                            ClienteClient clienteClient, UsuarioClient usuarioClient) {
        this.visitaRepository = visitaRepository;
        this.registroRepository = registroRepository;
        this.clienteClient = clienteClient;
        this.usuarioClient = usuarioClient;
    }

    public DashboardDto resumen(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate fin = hasta != null ? hasta : hoy;
        if (fin.isBefore(inicio)) {
            LocalDate tmp = inicio;
            inicio = fin;
            fin = tmp;
        }
        LocalDateTime desdeTs = inicio.atStartOfDay();
        LocalDateTime hastaTs = fin.plusDays(1).atStartOfDay();

        List<Visita> visitas = visitaRepository.buscarParaReporte(desdeTs, hastaTs, null, null, null);

        long pendientes = contar(visitas, EstadoVisita.PENDIENTE);
        long enCurso = contar(visitas, EstadoVisita.EN_CURSO);
        long finalizadas = contar(visitas, EstadoVisita.FINALIZADA);
        long canceladas = contar(visitas, EstadoVisita.CANCELADA);

        double cumplimiento = 0;
        if (finalizadas + canceladas > 0) {
            cumplimiento = Math.round(finalizadas * 1000.0 / (finalizadas + canceladas)) / 10.0;
        }

        List<Long> ids = visitas.stream().map(Visita::getId).toList();
        List<RegistroVisita> registros = ids.isEmpty() ? List.of() : registroRepository.findByVisitaIdIn(ids);
        double promedio = registros.stream()
                .filter(r -> r.getIngresoFechaHora() != null && r.getEgresoFechaHora() != null)
                .mapToLong(r -> Duration.between(r.getIngresoFechaHora(), r.getEgresoFechaHora()).toMinutes())
                .average().orElse(0);
        promedio = Math.round(promedio * 10.0) / 10.0;

        Map<LocalDate, List<Visita>> porFecha = visitas.stream()
                .collect(Collectors.groupingBy(v -> v.getFechaProgramada().toLocalDate(), TreeMap::new, Collectors.toList()));
        List<DashboardDto.DiaDto> dias = porFecha.entrySet().stream()
                .map(e -> new DashboardDto.DiaDto(e.getKey(), e.getValue().size(),
                        contar(e.getValue(), EstadoVisita.FINALIZADA)))
                .toList();

        Map<Long, List<Visita>> porTecnico = visitas.stream()
                .collect(Collectors.groupingBy(Visita::getTecnicoId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, UsuarioResumen> usuarios = usuarioClient.porLote(porTecnico.keySet());
        List<DashboardDto.TecnicoDto> tecnicos = porTecnico.entrySet().stream()
                .map(e -> new DashboardDto.TecnicoDto(e.getKey(),
                        usuarios.containsKey(e.getKey()) ? usuarios.get(e.getKey()).nombre() : "Tecnico #" + e.getKey(),
                        e.getValue().size(),
                        contar(e.getValue(), EstadoVisita.FINALIZADA),
                        contar(e.getValue(), EstadoVisita.PENDIENTE)))
                .sorted(Comparator.comparingLong(DashboardDto.TecnicoDto::total).reversed())
                .toList();

        List<DashboardDto.EstadoDto> estados = List.of(
                new DashboardDto.EstadoDto("Pendiente", pendientes),
                new DashboardDto.EstadoDto("En curso", enCurso),
                new DashboardDto.EstadoDto("Finalizada", finalizadas),
                new DashboardDto.EstadoDto("Cancelada", canceladas));

        Map<Long, ClienteResumen> clientes = clienteClient.porLote(
                visitas.stream().map(Visita::getClienteId).distinct().toList());
        List<DashboardDto.MapaDto> mapa = visitas.stream()
                .map(v -> {
                    ClienteResumen c = clientes.get(v.getClienteId());
                    if (c == null || c.latitud() == null || c.longitud() == null) {
                        return null;
                    }
                    UsuarioResumen u = usuarios.get(v.getTecnicoId());
                    return new DashboardDto.MapaDto(v.getId(), c.nombre(), c.direccion(),
                            c.latitud().doubleValue(), c.longitud().doubleValue(),
                            v.getEstado().getNombre(),
                            u != null ? u.nombre() : "Tecnico #" + v.getTecnicoId(),
                            v.getFechaProgramada());
                })
                .filter(Objects::nonNull)
                .toList();

        long visitasHoy = visitaRepository.countByFechaProgramadaBetween(
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay());
        long visitasMes = visitaRepository.countByFechaProgramadaBetween(
                hoy.withDayOfMonth(1).atStartOfDay(), hoy.plusDays(1).atStartOfDay());
        long tecnicosActivos = usuarios.values().stream()
                .filter(u -> "TECNICO".equalsIgnoreCase(u.rol()) && u.activo()).count();

        return new DashboardDto(inicio, fin, visitas.size(), pendientes, enCurso, finalizadas, canceladas,
                visitasHoy, visitasMes, clienteClient.totalActivos(), tecnicosActivos, cumplimiento, promedio,
                dias, tecnicos, estados, mapa);
    }

    private long contar(List<Visita> visitas, long estadoId) {
        return visitas.stream().filter(v -> v.getEstado().getId() == estadoId).count();
    }
}
