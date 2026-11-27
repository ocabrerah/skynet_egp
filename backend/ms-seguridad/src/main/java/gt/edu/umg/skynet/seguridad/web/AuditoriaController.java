package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.AuditoriaDto;
import gt.edu.umg.skynet.seguridad.dto.LoginBitacoraDto;
import gt.edu.umg.skynet.seguridad.service.AuditoriaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('AUDITORIA_VER')")
    public PageResponse<AuditoriaDto> listar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) String entidad,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        return auditoriaService.listar(usuarioId, accion, entidad, texto, desde, hasta, pagina, tamano);
    }

    @GetMapping("/logins")
    @PreAuthorize("hasAuthority('AUDITORIA_VER')")
    public PageResponse<LoginBitacoraDto> logins(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Boolean exitoso,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        return auditoriaService.listarLogins(username, exitoso, desde, hasta, pagina, tamano);
    }
}
