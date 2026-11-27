package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.client.ClienteClient;
import gt.edu.umg.skynet.visitas.client.UsuarioClient;
import gt.edu.umg.skynet.visitas.domain.Evidencia;
import gt.edu.umg.skynet.visitas.domain.RegistroVisita;
import gt.edu.umg.skynet.visitas.domain.Visita;
import gt.edu.umg.skynet.visitas.dto.ClienteResumen;
import gt.edu.umg.skynet.visitas.dto.EvidenciaDto;
import gt.edu.umg.skynet.visitas.dto.RegistroDto;
import gt.edu.umg.skynet.visitas.dto.UsuarioResumen;
import gt.edu.umg.skynet.visitas.dto.VisitaDto;
import gt.edu.umg.skynet.visitas.repo.EvidenciaRepository;
import gt.edu.umg.skynet.visitas.repo.RegistroVisitaRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Convierte visitas a DTO resolviendo cliente y tecnico en lote para evitar
 * el patron N+1 entre microservicios.
 */
@Component
public class VisitaMapper {

    private final ClienteClient clienteClient;
    private final UsuarioClient usuarioClient;
    private final RegistroVisitaRepository registroRepository;
    private final EvidenciaRepository evidenciaRepository;

    public VisitaMapper(ClienteClient clienteClient, UsuarioClient usuarioClient,
                        RegistroVisitaRepository registroRepository, EvidenciaRepository evidenciaRepository) {
        this.clienteClient = clienteClient;
        this.usuarioClient = usuarioClient;
        this.registroRepository = registroRepository;
        this.evidenciaRepository = evidenciaRepository;
    }

    public VisitaDto aDto(Visita visita) {
        return aDto(List.of(visita)).get(0);
    }

    public List<VisitaDto> aDto(List<Visita> visitas) {
        if (visitas.isEmpty()) {
            return List.of();
        }
        List<Long> ids = visitas.stream().map(Visita::getId).toList();
        List<Long> clientes = visitas.stream().map(Visita::getClienteId).distinct().toList();
        List<Long> tecnicos = visitas.stream().map(Visita::getTecnicoId).distinct().toList();

        Map<Long, ClienteResumen> mapaClientes = clienteClient.porLote(clientes);
        Map<Long, UsuarioResumen> mapaUsuarios = usuarioClient.porLote(tecnicos);

        Map<Long, RegistroVisita> registros = registroRepository.findByVisitaIdIn(ids).stream()
                .collect(Collectors.toMap(RegistroVisita::getVisitaId, Function.identity(), (a, b) -> a));
        Map<Long, List<Evidencia>> evidencias = evidenciaRepository.findByVisitaIdInOrderByFechaHoraAsc(ids)
                .stream().collect(Collectors.groupingBy(Evidencia::getVisitaId));

        List<VisitaDto> resultado = new ArrayList<>(visitas.size());
        for (Visita v : visitas) {
            ClienteResumen c = mapaClientes.get(v.getClienteId());
            UsuarioResumen u = mapaUsuarios.get(v.getTecnicoId());
            resultado.add(new VisitaDto(
                    v.getId(), v.getClienteId(),
                    c != null ? c.nombre() : "Cliente #" + v.getClienteId(),
                    c != null ? c.direccion() : null,
                    c != null ? c.telefono() : null,
                    c != null ? c.email() : null,
                    c != null && c.latitud() != null ? c.latitud().doubleValue() : null,
                    c != null && c.longitud() != null ? c.longitud().doubleValue() : null,
                    v.getTecnicoId(),
                    u != null ? u.nombre() : "Tecnico #" + v.getTecnicoId(),
                    v.getSupervisorId(),
                    v.getTipoVisita().getId(), v.getTipoVisita().getNombre(),
                    v.getEstado().getId(), v.getEstado().getNombre(),
                    v.getFechaProgramada(), v.getObservaciones(), v.getFechaCreacion(),
                    RegistroDto.from(registros.get(v.getId())),
                    v.isReporteGenerado(), v.isReporteEnviado(), v.getMotivoCancelacion(),
                    evidencias.getOrDefault(v.getId(), List.of()).stream().map(EvidenciaDto::from).toList()));
        }
        return resultado;
    }
}
