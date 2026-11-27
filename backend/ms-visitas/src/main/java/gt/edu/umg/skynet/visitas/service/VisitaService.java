package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.client.AuditoriaClient;
import gt.edu.umg.skynet.visitas.client.ClienteClient;
import gt.edu.umg.skynet.visitas.client.ReporteClient;
import gt.edu.umg.skynet.visitas.client.UsuarioClient;
import gt.edu.umg.skynet.visitas.domain.EstadoVisita;
import gt.edu.umg.skynet.visitas.domain.Evidencia;
import gt.edu.umg.skynet.visitas.domain.RegistroVisita;
import gt.edu.umg.skynet.visitas.domain.Visita;
import gt.edu.umg.skynet.visitas.dto.*;
import gt.edu.umg.skynet.visitas.error.ConflictoException;
import gt.edu.umg.skynet.visitas.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.visitas.error.ReglaNegocioException;
import gt.edu.umg.skynet.visitas.repo.EvidenciaRepository;
import gt.edu.umg.skynet.visitas.repo.RegistroVisitaRepository;
import gt.edu.umg.skynet.visitas.repo.VisitaRepository;
import gt.edu.umg.skynet.visitas.security.UsuarioPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio de las visitas tecnicas:
 * RN-02 un solo ingreso por visita, RN-03 no hay egreso sin ingreso,
 * RN-04 no se cancela una visita finalizada, RN-05 el tecnico solo opera
 * sus visitas del dia y RN-06 la cancelacion exige motivo.
 */
@Service
@Transactional
public class VisitaService {

    private final VisitaRepository visitaRepository;
    private final RegistroVisitaRepository registroRepository;
    private final EvidenciaRepository evidenciaRepository;
    private final TipoVisitaService tipoVisitaService;
    private final ClienteClient clienteClient;
    private final UsuarioClient usuarioClient;
    private final ReporteClient reporteClient;
    private final VisitaMapper mapper;
    private final EvidenciaStorage storage;
    private final AuditoriaClient auditoria;

    public VisitaService(VisitaRepository visitaRepository, RegistroVisitaRepository registroRepository,
                         EvidenciaRepository evidenciaRepository, TipoVisitaService tipoVisitaService,
                         ClienteClient clienteClient, UsuarioClient usuarioClient, ReporteClient reporteClient,
                         VisitaMapper mapper, EvidenciaStorage storage, AuditoriaClient auditoria) {
        this.visitaRepository = visitaRepository;
        this.registroRepository = registroRepository;
        this.evidenciaRepository = evidenciaRepository;
        this.tipoVisitaService = tipoVisitaService;
        this.clienteClient = clienteClient;
        this.usuarioClient = usuarioClient;
        this.reporteClient = reporteClient;
        this.mapper = mapper;
        this.storage = storage;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public Page<VisitaDto> listar(LocalDateTime desde, LocalDateTime hasta, Long estadoId, Long tecnicoId,
                                  Long clienteId, String texto, Pageable pageable) {
        String filtro = texto == null || texto.isBlank() ? null : "%" + texto.trim().toLowerCase() + "%";
        return visitaRepository.buscar(desde, hasta, estadoId, tecnicoId, clienteId, filtro, pageable)
                .map(mapper::aDto);
    }

    @Transactional(readOnly = true)
    public List<VisitaDto> listarParaReporte(LocalDate desde, LocalDate hasta, Long estadoId,
                                             Long tecnicoId, Long clienteId) {
        LocalDateTime inicio = desde != null ? desde.atStartOfDay() : LocalDateTime.now().minusYears(1);
        LocalDateTime fin = hasta != null ? hasta.plusDays(1).atStartOfDay() : LocalDateTime.now().plusYears(1);
        return mapper.aDto(visitaRepository.buscarParaReporte(inicio, fin, estadoId, tecnicoId, clienteId));
    }

    @Transactional(readOnly = true)
    public VisitaDto obtener(Long id) {
        return mapper.aDto(obtenerEntidad(id));
    }

    @Transactional(readOnly = true)
    public List<VisitaDto> misVisitas(UsuarioPrincipal principal, LocalDate desde, LocalDate hasta) {
        LocalDate inicio = desde != null ? desde : LocalDate.now().minusDays(7);
        LocalDate fin = hasta != null ? hasta : LocalDate.now().plusDays(30);
        List<Visita> visitas = visitaRepository
                .findByTecnicoIdAndFechaProgramadaBetweenOrderByFechaProgramadaAsc(
                        principal.id(), inicio.atStartOfDay(), fin.atTime(23, 59, 59));
        return mapper.aDto(visitas);
    }

    public VisitaDto crear(VisitaRequest request, UsuarioPrincipal principal, String ip) {
        validarClienteYtecnico(request);
        validarFechaFutura(request.fechaProgramada());
        if (visitaRepository.existsByTecnicoIdAndFechaProgramada(request.tecnicoId(), request.fechaProgramada())) {
            throw new ConflictoException("El tecnico ya tiene una visita programada en ese mismo horario");
        }

        Visita visita = new Visita();
        visita.setClienteId(request.clienteId());
        visita.setTecnicoId(request.tecnicoId());
        visita.setTipoVisita(tipoVisitaService.obtenerEntidad(request.tipoVisitaId()));
        EstadoVisita pendiente = new EstadoVisita();
        pendiente.setId(EstadoVisita.PENDIENTE);
        visita.setEstado(pendiente);
        visita.setFechaProgramada(request.fechaProgramada());
        visita.setObservaciones(request.observaciones());
        if (!"TECNICO".equals(principal.rol())) {
            visita.setSupervisorId(principal.id());
        }
        Visita guardada = visitaRepository.save(visita);
        auditoria.registrar(principal.id(), principal.nombre(), "CREAR", "VISITA", guardada.getId(),
                "Visita planificada para el cliente " + request.clienteId() + " con el tecnico " + request.tecnicoId(), ip);
        return mapper.aDto(guardada);
    }

    public VisitaDto actualizar(Long id, VisitaRequest request, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        if (visita.getEstado().getId() != EstadoVisita.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden reprogramar visitas en estado Pendiente");
        }
        validarClienteYtecnico(request);
        if (visitaRepository.existsByTecnicoIdAndFechaProgramadaAndIdNot(
                request.tecnicoId(), request.fechaProgramada(), id)) {
            throw new ConflictoException("El tecnico ya tiene una visita programada en ese mismo horario");
        }
        visita.setClienteId(request.clienteId());
        visita.setTecnicoId(request.tecnicoId());
        visita.setTipoVisita(tipoVisitaService.obtenerEntidad(request.tipoVisitaId()));
        visita.setFechaProgramada(request.fechaProgramada());
        visita.setObservaciones(request.observaciones());
        Visita guardada = visitaRepository.save(visita);
        auditoria.registrar(principal.id(), principal.nombre(), "EDITAR", "VISITA", id,
                "Visita reprogramada para " + request.fechaProgramada(), ip);
        return mapper.aDto(guardada);
    }

    public VisitaDto cancelar(Long id, String motivo, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        if (visita.getEstado().getId() == EstadoVisita.FINALIZADA) {
            throw new ReglaNegocioException("RN-04: no se puede cancelar una visita finalizada");
        }
        if (visita.getEstado().getId() == EstadoVisita.CANCELADA) {
            throw new ReglaNegocioException("La visita ya se encuentra cancelada");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("RN-06: el motivo de cancelacion es obligatorio");
        }
        EstadoVisita cancelada = new EstadoVisita();
        cancelada.setId(EstadoVisita.CANCELADA);
        visita.setEstado(cancelada);
        visita.setMotivoCancelacion(motivo.trim());
        Visita guardada = visitaRepository.save(visita);
        auditoria.registrar(principal.id(), principal.nombre(), "CANCELAR", "VISITA", id,
                "Visita cancelada. Motivo: " + motivo.trim(), ip);
        return mapper.aDto(guardada);
    }

    public VisitaDto registrarIngreso(Long id, MarcacionRequest request, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        verificarTecnico(visita, principal);
        if (visita.getEstado().getId() != EstadoVisita.PENDIENTE) {
            throw new ReglaNegocioException("Solo se puede registrar ingreso en una visita Pendiente");
        }
        RegistroVisita registro = registroRepository.findByVisitaId(id).orElseGet(() -> {
            RegistroVisita nuevo = new RegistroVisita();
            nuevo.setVisitaId(id);
            return nuevo;
        });
        if (registro.getIngresoFechaHora() != null) {
            throw new ReglaNegocioException("RN-02: la visita ya tiene un ingreso registrado");
        }
        registro.setIngresoFechaHora(LocalDateTime.now());
        if (request != null) {
            registro.setIngresoLat(request.latitud());
            registro.setIngresoLng(request.longitud());
            registro.setComentario(request.comentario());
        }
        registroRepository.save(registro);

        EstadoVisita enCurso = new EstadoVisita();
        enCurso.setId(EstadoVisita.EN_CURSO);
        visita.setEstado(enCurso);
        visitaRepository.save(visita);

        auditoria.registrar(principal.id(), principal.nombre(), "INGRESO", "VISITA", id,
                "Ingreso registrado" + (request != null && request.latitud() != null ? " con geolocalizacion" : ""), ip);
        return mapper.aDto(visita);
    }

    public VisitaDto registrarEgreso(Long id, MarcacionRequest request, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        verificarTecnico(visita, principal);
        if (visita.getEstado().getId() != EstadoVisita.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede registrar egreso en una visita En curso");
        }
        RegistroVisita registro = registroRepository.findByVisitaId(id)
                .orElseThrow(() -> new ReglaNegocioException("RN-03: no existe ingreso registrado para esta visita"));
        if (registro.getIngresoFechaHora() == null) {
            throw new ReglaNegocioException("RN-03: no se puede registrar el egreso sin el ingreso");
        }
        if (registro.getEgresoFechaHora() != null) {
            throw new ReglaNegocioException("La visita ya tiene un egreso registrado");
        }
        registro.setEgresoFechaHora(LocalDateTime.now());
        if (request != null) {
            registro.setEgresoLat(request.latitud());
            registro.setEgresoLng(request.longitud());
            if (request.comentario() != null && !request.comentario().isBlank()) {
                registro.setComentario(request.comentario());
            }
        }
        registroRepository.save(registro);

        EstadoVisita finalizada = new EstadoVisita();
        finalizada.setId(EstadoVisita.FINALIZADA);
        visita.setEstado(finalizada);
        visita.setReporteGenerado(true);
        visita.setReporteFecha(LocalDateTime.now());
        visitaRepository.save(visita);

        auditoria.registrar(principal.id(), principal.nombre(), "EGRESO", "VISITA", id,
                "Egreso registrado y visita finalizada", ip);

        // Envio automatico del reporte al cliente (REQ-042); un fallo no revierte la visita.
        if (reporteClient.enviarCorreoVisita(id)) {
            visita.setReporteEnviado(true);
            visita.setReporteFecha(LocalDateTime.now());
            visitaRepository.save(visita);
        }
        return mapper.aDto(visita);
    }

    public EvidenciaDto agregarComentario(Long id, EvidenciaRequest request, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        verificarTecnico(visita, principal);
        if (visita.getEstado().getId() == EstadoVisita.PENDIENTE) {
            throw new ReglaNegocioException("Debe registrar el ingreso antes de agregar evidencias");
        }
        Evidencia evidencia = new Evidencia();
        evidencia.setVisitaId(id);
        evidencia.setTipo(request.tipo());
        evidencia.setUrlOComentario(request.urlOComentario().trim());
        Evidencia guardada = evidenciaRepository.save(evidencia);
        auditoria.registrar(principal.id(), principal.nombre(), "EVIDENCIA", "VISITA", id,
                "Evidencia " + request.tipo() + " registrada", ip);
        return EvidenciaDto.from(guardada);
    }

    public EvidenciaDto agregarArchivo(Long id, MultipartFile archivo, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        verificarTecnico(visita, principal);
        if (visita.getEstado().getId() == EstadoVisita.PENDIENTE) {
            throw new ReglaNegocioException("Debe registrar el ingreso antes de adjuntar archivos");
        }
        String nombre = storage.guardar(archivo);
        Evidencia evidencia = new Evidencia();
        evidencia.setVisitaId(id);
        evidencia.setTipo("ARCHIVO");
        evidencia.setNombreArchivo(nombre);
        evidencia.setUrlOComentario("/api/evidencias/" + nombre);
        Evidencia guardada = evidenciaRepository.save(evidencia);
        auditoria.registrar(principal.id(), principal.nombre(), "EVIDENCIA", "VISITA", id,
                "Archivo adjuntado: " + archivo.getOriginalFilename(), ip);
        return EvidenciaDto.from(guardada);
    }

    public VisitaDto reenviarReporte(Long id, UsuarioPrincipal principal, String ip) {
        Visita visita = obtenerEntidad(id);
        if (visita.getEstado().getId() != EstadoVisita.FINALIZADA) {
            throw new ReglaNegocioException("Solo se puede reenviar el reporte de una visita finalizada");
        }
        boolean enviado = reporteClient.enviarCorreoVisita(id);
        if (!enviado) {
            throw new ReglaNegocioException("No fue posible enviar el correo. Verifique el servicio de reportes");
        }
        visita.setReporteEnviado(true);
        visita.setReporteFecha(LocalDateTime.now());
        visitaRepository.save(visita);
        auditoria.registrar(principal.id(), principal.nombre(), "REPORTE", "VISITA", id,
                "Reporte reenviado por correo", ip);
        return mapper.aDto(visita);
    }

    @Transactional(readOnly = true)
    public Visita obtenerEntidad(Long id) {
        return visitaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Visita no encontrada con id " + id));
    }

    private void validarClienteYtecnico(VisitaRequest request) {
        ClienteResumen cliente = clienteClient.obtener(request.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro el cliente con id " + request.clienteId()));
        if (!cliente.activo()) {
            throw new ReglaNegocioException("El cliente esta inactivo y no admite nuevas visitas");
        }
        UsuarioResumen tecnico = usuarioClient.obtener(request.tecnicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro el tecnico con id " + request.tecnicoId()));
        if (!tecnico.activo()) {
            throw new ReglaNegocioException("El tecnico seleccionado esta inactivo");
        }
        if (!"TECNICO".equalsIgnoreCase(tecnico.rol())) {
            throw new ReglaNegocioException("El usuario seleccionado no tiene rol TECNICO");
        }
    }

    private void validarFechaFutura(LocalDateTime fecha) {
        if (fecha.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new ReglaNegocioException("No se puede planificar una visita en una fecha u hora pasada");
        }
    }

    /** RN-05: el tecnico solo puede operar sus propias visitas y del dia en curso. */
    private void verificarTecnico(Visita visita, UsuarioPrincipal principal) {
        if (!"TECNICO".equalsIgnoreCase(principal.rol())) {
            return;
        }
        if (!visita.getTecnicoId().equals(principal.id())) {
            throw new AccessDeniedException("La visita esta asignada a otro tecnico");
        }
        if (!visita.getFechaProgramada().toLocalDate().equals(LocalDate.now())) {
            throw new ReglaNegocioException("RN-05: solo puede registrar marcaciones en sus visitas del dia");
        }
    }
}
