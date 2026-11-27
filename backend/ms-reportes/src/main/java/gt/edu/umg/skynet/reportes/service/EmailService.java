package gt.edu.umg.skynet.reportes.service;

import gt.edu.umg.skynet.reportes.dto.EnvioResultado;
import gt.edu.umg.skynet.reportes.dto.VisitaDto;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Envio automatico del reporte de visita al cliente (REQ-042).
 * Si MAIL_ENABLED=false el envio se simula y se registra en el log, de modo
 * que el flujo completo pueda demostrarse sin un servidor SMTP real.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final JavaMailSender mailSender;
    private final ParametroService parametros;

    @Value("${app.correo.habilitado:false}")
    private boolean habilitado;

    @Value("${app.correo.remitente:reportes@skynet.com.gt}")
    private String remitente;

    @Value("${app.correo.nombre-remitente:SkyNet S.A.}")
    private String nombreRemitente;

    @Value("${app.correo.copia-supervision:}")
    private String copiaSupervision;

    public EmailService(JavaMailSender mailSender, ParametroService parametros) {
        this.mailSender = mailSender;
        this.parametros = parametros;
    }

    public EnvioResultado enviarReporteVisita(VisitaDto visita, byte[] pdf) {
        String destino = visita.clienteEmail();
        if (destino == null || destino.isBlank()) {
            return new EnvioResultado(false, false, null,
                    "El cliente no tiene correo registrado; no se envio el reporte");
        }
        String html = construirHtml(visita);
        String asunto = "Reporte de visita tecnica No. " + visita.id() + " - " + parametros.empresa();

        if (!habilitado) {
            log.info("[CORREO SIMULADO] Para: {} | Asunto: {} | Visita: {} | Adjunto: {} bytes",
                    destino, asunto, visita.id(), pdf.length);
            return new EnvioResultado(true, true, destino,
                    "Envio simulado (MAIL_ENABLED=false). Configure SMTP para el envio real");
        }
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");
            helper.setFrom(new InternetAddress(remitente, nombreRemitente, "UTF-8"));
            helper.setTo(destino);
            if (copiaSupervision != null && !copiaSupervision.isBlank()) {
                helper.setCc(copiaSupervision.split(","));
            }
            helper.setSubject(asunto);
            helper.setText(html, true);
            helper.addAttachment("reporte-visita-" + visita.id() + ".pdf",
                    new org.springframework.core.io.ByteArrayResource(pdf), "application/pdf");
            mailSender.send(mensaje);
            return new EnvioResultado(true, false, destino, "Correo enviado correctamente");
        } catch (Exception ex) {
            log.error("No se pudo enviar el correo de la visita {}: {}", visita.id(), ex.getMessage());
            return new EnvioResultado(false, false, destino, "No se pudo enviar el correo: " + ex.getMessage());
        }
    }

    String construirHtml(VisitaDto v) {
        String plantilla = parametros.plantillaCorreo();
        String ingreso = v.registro() != null && v.registro().ingresoFechaHora() != null
                ? HORA.format(v.registro().ingresoFechaHora()) : "sin registrar";
        String egreso = v.registro() != null && v.registro().egresoFechaHora() != null
                ? HORA.format(v.registro().egresoFechaHora()) : "sin registrar";
        return plantilla
                .replace("{{cliente}}", seguro(v.clienteNombre()))
                .replace("{{tecnico}}", seguro(v.tecnicoNombre()))
                .replace("{{fecha}}", v.fechaProgramada() != null ? FECHA.format(v.fechaProgramada()) : "-")
                .replace("{{hora_ingreso}}", ingreso)
                .replace("{{hora_egreso}}", egreso)
                .replace("{{tipo_visita}}", seguro(v.tipoVisita()))
                .replace("{{direccion}}", seguro(v.clienteDireccion()))
                .replace("{{observaciones}}", seguro(v.observaciones()))
                .replace("{{empresa}}", parametros.empresa())
                .replace("{{telefono}}", parametros.telefono());
    }

    private String seguro(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }
}
