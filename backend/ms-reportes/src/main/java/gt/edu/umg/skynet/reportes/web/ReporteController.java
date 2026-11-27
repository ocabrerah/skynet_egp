package gt.edu.umg.skynet.reportes.web;

import gt.edu.umg.skynet.reportes.client.AuditoriaClient;
import gt.edu.umg.skynet.reportes.dto.EnvioResultado;
import gt.edu.umg.skynet.reportes.dto.VisitaDto;
import gt.edu.umg.skynet.reportes.security.RequestUtils;
import gt.edu.umg.skynet.reportes.security.SecurityUtils;
import gt.edu.umg.skynet.reportes.security.UsuarioPrincipal;
import gt.edu.umg.skynet.reportes.service.ReporteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** Generacion y envio de reportes en PDF y Excel (REQ-040 a REQ-042). */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService service;
    private final AuditoriaClient auditoria;

    public ReporteController(ReporteService service, AuditoriaClient auditoria) {
        this.service = service;
        this.auditoria = auditoria;
    }

    @GetMapping("/visitas/pdf")
    @PreAuthorize("hasAuthority('REPORTE_EXPORTAR')")
    public ResponseEntity<byte[]> visitasPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        byte[] pdf = service.pdfVisitas(desde, hasta, estadoId, tecnicoId, clienteId, principal.nombre());
        auditoria.registrar(principal.id(), principal.nombre(), "EXPORTAR", "REPORTE", null,
                "Reporte de visitas en PDF", RequestUtils.ip(http));
        return archivo(pdf, service.nombreArchivo("visitas", "pdf"), MediaType.APPLICATION_PDF);
    }

    @GetMapping("/visitas/excel")
    @PreAuthorize("hasAuthority('REPORTE_EXPORTAR')")
    public ResponseEntity<byte[]> visitasExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        byte[] excel = service.excelVisitas(desde, hasta, estadoId, tecnicoId, clienteId);
        auditoria.registrar(principal.id(), principal.nombre(), "EXPORTAR", "REPORTE", null,
                "Reporte de visitas en Excel", RequestUtils.ip(http));
        return archivo(excel, service.nombreArchivo("visitas", "xlsx"),
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @GetMapping("/clientes/pdf")
    @PreAuthorize("hasAuthority('REPORTE_EXPORTAR')")
    public ResponseEntity<byte[]> clientesPdf(@RequestParam(defaultValue = "true") boolean soloActivos,
                                              HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        byte[] pdf = service.pdfClientes(soloActivos, principal.nombre());
        auditoria.registrar(principal.id(), principal.nombre(), "EXPORTAR", "REPORTE", null,
                "Reporte de clientes en PDF", RequestUtils.ip(http));
        return archivo(pdf, service.nombreArchivo("clientes", "pdf"), MediaType.APPLICATION_PDF);
    }

    @GetMapping("/clientes/excel")
    @PreAuthorize("hasAuthority('REPORTE_EXPORTAR')")
    public ResponseEntity<byte[]> clientesExcel(@RequestParam(defaultValue = "true") boolean soloActivos,
                                                HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        byte[] excel = service.excelClientes(soloActivos);
        auditoria.registrar(principal.id(), principal.nombre(), "EXPORTAR", "REPORTE", null,
                "Reporte de clientes en Excel", RequestUtils.ip(http));
        return archivo(excel, service.nombreArchivo("clientes", "xlsx"),
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @GetMapping("/visitas/{id}/pdf")
    @PreAuthorize("hasAnyAuthority('REPORTE_EXPORTAR','REPORTE_VER')")
    public ResponseEntity<byte[]> visitaPdf(@PathVariable Long id, HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        verificarPropiedad(id, principal);
        byte[] pdf = service.pdfVisita(id, principal.nombre());
        auditoria.registrar(principal.id(), principal.nombre(), "EXPORTAR", "VISITA", id,
                "Reporte individual de la visita en PDF", RequestUtils.ip(http));
        return archivo(pdf, service.nombreArchivo("visita_" + id, "pdf"), MediaType.APPLICATION_PDF);
    }

    @PostMapping("/visitas/{id}/correo")
    @PreAuthorize("hasAnyAuthority('REPORTE_EXPORTAR','REPORTE_VER')")
    public EnvioResultado enviarCorreo(@PathVariable Long id, HttpServletRequest http) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        verificarPropiedad(id, principal);
        EnvioResultado resultado = service.enviarReporteVisita(id);
        auditoria.registrar(principal.id(), principal.nombre(), "ENVIAR", "REPORTE", id,
                "Reporte enviado a " + resultado.destinatario() + ": " + resultado.detalle(),
                RequestUtils.ip(http));
        return resultado;
    }

    /** Un tecnico solo puede descargar o enviar los reportes de sus propias visitas. */
    private void verificarPropiedad(Long id, UsuarioPrincipal principal) {
        if (!"TECNICO".equalsIgnoreCase(principal.rol())) {
            return;
        }
        VisitaDto visita = service.visita(id);
        if (!visita.tecnicoId().equals(principal.id())) {
            throw new AccessDeniedException("La visita pertenece a otro tecnico");
        }
    }

    private ResponseEntity<byte[]> archivo(byte[] contenido, String nombre, MediaType tipo) {
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(contenido);
    }
}
