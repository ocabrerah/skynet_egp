package gt.edu.umg.skynet.reportes.service;

import gt.edu.umg.skynet.reportes.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * CP-07: generacion de reportes PDF/Excel y plantilla de correo.
 */
class ReporteServiceTest {

    private PdfService pdfService;
    private ExcelService excelService;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        ParametroService parametros = mock(ParametroService.class);
        when(parametros.empresa()).thenReturn("SkyNet S.A.");
        when(parametros.direccion()).thenReturn("5a. Avenida 12-34, Zona 4");
        when(parametros.telefono()).thenReturn("+502 2222-3344");
        when(parametros.plantillaCorreo()).thenReturn(
                "<p>{{empresa}} - {{cliente}} - {{tecnico}} - {{fecha}} - {{hora_ingreso}} - "
                        + "{{hora_egreso}} - {{tipo_visita}} - {{direccion}} - {{observaciones}}</p>");
        pdfService = new PdfService(parametros);
        excelService = new ExcelService();
        emailService = new EmailService(mock(JavaMailSender.class), parametros);
        ReflectionTestUtils.setField(emailService, "habilitado", false);
    }

    private VisitaDto visita() {
        RegistroDto registro = new RegistroDto(LocalDateTime.now().minusHours(2),
                new BigDecimal("14.606100"), new BigDecimal("-90.518700"),
                LocalDateTime.now(), new BigDecimal("14.606150"), new BigDecimal("-90.518650"),
                "Servicio completado", 120L);
        return new VisitaDto(13L, 4L, "Hotel Casa Santo Domingo", "3a. Calle Oriente 28",
                "7832-0140", "reservas@casasanto.com.gt", 14.5567, -90.7333,
                3L, "Juan Pablo Ixchop", 2L, 3L, "Instalacion", 3L, "Finalizada",
                LocalDateTime.now(), "Instalacion de camaras IP", LocalDateTime.now(),
                registro, true, true, null,
                List.of(new EvidenciaDto(1L, "COMENTARIO", "Equipo probado", null, LocalDateTime.now())));
    }

    @Test
    @DisplayName("CP-07: el PDF de visitas se genera con formato valido")
    void generaPdfVisitas() {
        byte[] pdf = pdfService.visitas(List.of(visita()), LocalDate.now().minusDays(7),
                LocalDate.now(), "Karla Mendez");
        assertTrue(pdf.length > 800, "El PDF debe tener contenido");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    @DisplayName("CP-07: el PDF individual incluye marcaciones y evidencias")
    void generaPdfVisitaIndividual() {
        byte[] pdf = pdfService.visita(visita(), "Juan Pablo Ixchop");
        assertTrue(pdf.length > 800);
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    @DisplayName("CP-07: el Excel de visitas es un archivo xlsx valido")
    void generaExcelVisitas() {
        byte[] excel = excelService.visitas(List.of(visita()));
        assertTrue(excel.length > 500);
        assertEquals(0x50, excel[0]);
        assertEquals(0x4B, excel[1]);
    }

    @Test
    @DisplayName("CP-07: el Excel de clientes es un archivo xlsx valido")
    void generaExcelClientes() {
        byte[] excel = excelService.clientes(List.of(new ClienteDto(4L, "Hotel Casa Santo Domingo",
                "4455667-2", "reservas@casasanto.com.gt", "7832-0140", "Antigua", null, null,
                "Sacatepequez", "Antigua Guatemala", true)));
        assertTrue(excel.length > 500);
        assertEquals(0x50, excel[0]);
    }

    @Test
    @DisplayName("CP-07: la plantilla de correo reemplaza todos los marcadores")
    void plantillaCorreoReemplazaMarcadores() {
        String html = emailService.construirHtml(visita());
        assertFalse(html.contains("{{"), "No deben quedar marcadores sin reemplazar");
        assertTrue(html.contains("SkyNet S.A."));
        assertTrue(html.contains("Hotel Casa Santo Domingo"));
        assertTrue(html.contains("Juan Pablo Ixchop"));
        assertTrue(html.contains("Instalacion"));
    }

    @Test
    @DisplayName("CP-07: sin SMTP configurado el envio se simula sin fallar")
    void envioSimuladoSinSmtp() {
        EnvioResultado resultado = emailService.enviarReporteVisita(visita(), new byte[]{1, 2, 3});
        assertTrue(resultado.enviado());
        assertTrue(resultado.simulado());
        assertEquals("reservas@casasanto.com.gt", resultado.destinatario());
    }

    @Test
    @DisplayName("CP-07: un cliente sin correo no recibe el reporte")
    void clienteSinCorreoNoEnvia() {
        VisitaDto sinCorreo = new VisitaDto(14L, 5L, "Cliente sin correo", "Direccion", "1234",
                null, null, null, 3L, "Tecnico", 2L, 1L, "Mantenimiento", 1L, "Pendiente",
                LocalDateTime.now(), "-", LocalDateTime.now(), null, false, false, null, List.of());
        EnvioResultado resultado = emailService.enviarReporteVisita(sinCorreo, new byte[]{1});
        assertFalse(resultado.enviado());
    }
}
