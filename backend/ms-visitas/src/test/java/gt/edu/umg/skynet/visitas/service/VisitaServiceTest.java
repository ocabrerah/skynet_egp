package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.client.AuditoriaClient;
import gt.edu.umg.skynet.visitas.client.ClienteClient;
import gt.edu.umg.skynet.visitas.client.ReporteClient;
import gt.edu.umg.skynet.visitas.client.UsuarioClient;
import gt.edu.umg.skynet.visitas.domain.EstadoVisita;
import gt.edu.umg.skynet.visitas.domain.RegistroVisita;
import gt.edu.umg.skynet.visitas.domain.TipoVisita;
import gt.edu.umg.skynet.visitas.domain.Visita;
import gt.edu.umg.skynet.visitas.dto.ClienteResumen;
import gt.edu.umg.skynet.visitas.dto.MarcacionRequest;
import gt.edu.umg.skynet.visitas.dto.UsuarioResumen;
import gt.edu.umg.skynet.visitas.dto.VisitaRequest;
import gt.edu.umg.skynet.visitas.error.ReglaNegocioException;
import gt.edu.umg.skynet.visitas.repo.EvidenciaRepository;
import gt.edu.umg.skynet.visitas.repo.RegistroVisitaRepository;
import gt.edu.umg.skynet.visitas.repo.VisitaRepository;
import gt.edu.umg.skynet.visitas.security.UsuarioPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas de las reglas de negocio de visitas:
 * CP-03 maquina de estados, CP-05 alcance del tecnico y CP-06 cancelacion.
 */
class VisitaServiceTest {

    private VisitaRepository visitaRepository;
    private RegistroVisitaRepository registroRepository;
    private ClienteClient clienteClient;
    private UsuarioClient usuarioClient;
    private VisitaService service;

    private final UsuarioPrincipal supervisor = new UsuarioPrincipal(2L, "supervisor", "Karla Mendez", "SUPERVISOR");
    private final UsuarioPrincipal tecnico = new UsuarioPrincipal(3L, "tecnico1", "Juan Pablo Ixchop", "TECNICO");

    @BeforeEach
    void setUp() {
        visitaRepository = mock(VisitaRepository.class);
        registroRepository = mock(RegistroVisitaRepository.class);
        EvidenciaRepository evidenciaRepository = mock(EvidenciaRepository.class);
        TipoVisitaService tipoVisitaService = mock(TipoVisitaService.class);
        clienteClient = mock(ClienteClient.class);
        usuarioClient = mock(UsuarioClient.class);
        ReporteClient reporteClient = mock(ReporteClient.class);
        VisitaMapper mapper = mock(VisitaMapper.class);
        EvidenciaStorage storage = mock(EvidenciaStorage.class);
        AuditoriaClient auditoria = mock(AuditoriaClient.class);

        service = new VisitaService(visitaRepository, registroRepository, evidenciaRepository,
                tipoVisitaService, clienteClient, usuarioClient, reporteClient, mapper, storage, auditoria);
    }

    private Visita visita(long estadoId, long tecnicoId, LocalDateTime fecha) {
        TipoVisita tipo = new TipoVisita();
        tipo.setId(1L);
        tipo.setNombre("Mantenimiento preventivo");
        EstadoVisita estado = new EstadoVisita();
        estado.setId(estadoId);
        estado.setNombre("Estado " + estadoId);

        Visita v = new Visita();
        v.setId(13L);
        v.setClienteId(4L);
        v.setTecnicoId(tecnicoId);
        v.setTipoVisita(tipo);
        v.setEstado(estado);
        v.setFechaProgramada(fecha);
        return v;
    }

    @Test
    @DisplayName("CP-03: el ingreso pasa la visita de Pendiente a En curso y registra la hora")
    void ingresoCambiaEstado() {
        Visita v = visita(EstadoVisita.PENDIENTE, 3L, LocalDateTime.now());
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));
        when(registroRepository.findByVisitaId(13L)).thenReturn(Optional.empty());

        service.registrarIngreso(13L, new MarcacionRequest(new BigDecimal("14.606100"),
                new BigDecimal("-90.518700"), "Llegada a sitio"), tecnico, "127.0.0.1");

        assertEquals(EstadoVisita.EN_CURSO, v.getEstado().getId());
        verify(registroRepository).save(argThat(r -> r.getIngresoFechaHora() != null
                && r.getIngresoLat() != null));
    }

    @Test
    @DisplayName("CP-03: no se permite un segundo ingreso en la misma visita (RN-02)")
    void ingresoDuplicadoFalla() {
        Visita v = visita(EstadoVisita.EN_CURSO, 3L, LocalDateTime.now());
        RegistroVisita r = new RegistroVisita();
        r.setVisitaId(13L);
        r.setIngresoFechaHora(LocalDateTime.now().minusMinutes(10));
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));
        when(registroRepository.findByVisitaId(13L)).thenReturn(Optional.of(r));

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarIngreso(13L, null, tecnico, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-03: no se puede registrar egreso sin ingreso previo (RN-03)")
    void egresoSinIngresoFalla() {
        Visita v = visita(EstadoVisita.EN_CURSO, 3L, LocalDateTime.now());
        RegistroVisita r = new RegistroVisita();
        r.setVisitaId(13L);
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));
        when(registroRepository.findByVisitaId(13L)).thenReturn(Optional.of(r));

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarEgreso(13L, null, tecnico, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-03: el egreso finaliza la visita y calcula la duracion")
    void egresoFinalizaVisita() {
        Visita v = visita(EstadoVisita.EN_CURSO, 3L, LocalDateTime.now());
        RegistroVisita r = new RegistroVisita();
        r.setVisitaId(13L);
        r.setIngresoFechaHora(LocalDateTime.now().minusHours(2));
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));
        when(registroRepository.findByVisitaId(13L)).thenReturn(Optional.of(r));
        when(clienteClient.obtener(4L)).thenReturn(Optional.of(new ClienteResumen(4L, "Hotel Casa Santo Domingo",
                "4455667-2", "reservas@casasanto.com.gt", "7832-0140", "Antigua", null, null,
                "Sacatepequez", "Antigua Guatemala", true)));

        service.registrarEgreso(13L, null, tecnico, "127.0.0.1");

        assertEquals(EstadoVisita.FINALIZADA, v.getEstado().getId());
        assertTrue(v.isReporteGenerado());
        assertNotNull(r.getEgresoFechaHora());
    }

    @Test
    @DisplayName("CP-05: un tecnico no puede marcar visitas asignadas a otro tecnico")
    void tecnicoAjenoTecnicoFalla() {
        Visita v = visita(EstadoVisita.PENDIENTE, 4L, LocalDateTime.now());
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));

        assertThrows(AccessDeniedException.class,
                () -> service.registrarIngreso(13L, null, tecnico, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-05: un tecnico solo puede marcar sus visitas del dia")
    void tecnicoOtroDiaFalla() {
        Visita v = visita(EstadoVisita.PENDIENTE, 3L, LocalDate.now().plusDays(3).atTime(9, 0));
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarIngreso(13L, null, tecnico, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-06: la cancelacion exige motivo (RN-06)")
    void cancelarSinMotivoFalla() {
        Visita v = visita(EstadoVisita.PENDIENTE, 3L, LocalDateTime.now().plusDays(1));
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));

        assertThrows(ReglaNegocioException.class,
                () -> service.cancelar(13L, "  ", supervisor, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-06: una visita finalizada no se puede cancelar (RN-04)")
    void cancelarFinalizadaFalla() {
        Visita v = visita(EstadoVisita.FINALIZADA, 3L, LocalDateTime.now());
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));

        assertThrows(ReglaNegocioException.class,
                () -> service.cancelar(13L, "El cliente no estaba disponible", supervisor, "127.0.0.1"));
    }

    @Test
    @DisplayName("CP-06: cancelar una visita pendiente guarda el motivo")
    void cancelarPendienteGuardaMotivo() {
        Visita v = visita(EstadoVisita.PENDIENTE, 3L, LocalDateTime.now().plusDays(1));
        when(visitaRepository.findById(13L)).thenReturn(Optional.of(v));
        when(visitaRepository.save(any(Visita.class))).thenAnswer(i -> i.getArgument(0));

        service.cancelar(13L, "Solicitud del cliente", supervisor, "127.0.0.1");

        assertEquals(EstadoVisita.CANCELADA, v.getEstado().getId());
        assertEquals("Solicitud del cliente", v.getMotivoCancelacion());
    }

    @Test
    @DisplayName("No se planifica una visita en una fecha pasada")
    void crearConFechaPasadaFalla() {
        when(clienteClient.obtener(4L)).thenReturn(Optional.of(new ClienteResumen(4L, "Hotel Casa Santo Domingo",
                "4455667-2", "reservas@casasanto.com.gt", "7832-0140", "Antigua", null, null,
                "Sacatepequez", "Antigua Guatemala", true)));
        when(usuarioClient.obtener(3L)).thenReturn(Optional.of(new UsuarioResumen(3L, "Juan Pablo Ixchop",
                "tecnico1", "tecnico1@skynet.com.gt", "TECNICO", true)));

        VisitaRequest request = new VisitaRequest(4L, 3L, 1L, LocalDateTime.now().minusDays(2), "Prueba");

        assertThrows(ReglaNegocioException.class,
                () -> service.crear(request, supervisor, "127.0.0.1"));
    }
}
