package gt.edu.umg.skynet.visitas.web;

import gt.edu.umg.skynet.visitas.dto.*;
import gt.edu.umg.skynet.visitas.security.RequestUtils;
import gt.edu.umg.skynet.visitas.security.SecurityUtils;
import gt.edu.umg.skynet.visitas.security.UsuarioPrincipal;
import gt.edu.umg.skynet.visitas.service.VisitaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Gestion y ejecucion de visitas tecnicas (REQ-030 a REQ-042). */
@RestController
@RequestMapping("/api/visitas")
public class VisitaController {

    private final VisitaService service;

    public VisitaController(VisitaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('VISITA_VER_TODAS','VISITA_EJECUTAR')")
    public PageResponse<VisitaDto> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        Long filtroTecnico = "TECNICO".equalsIgnoreCase(principal.rol()) ? principal.id() : tecnicoId;
        Page<VisitaDto> page = service.listar(
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                estadoId, filtroTecnico, clienteId, texto,
                PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamano, 1), 100),
                        Sort.by(Sort.Direction.DESC, "fechaProgramada")));
        return PageResponse.de(page, v -> v);
    }

    @GetMapping("/mis-visitas")
    public List<VisitaDto> misVisitas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.misVisitas(SecurityUtils.actual(), desde, hasta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('VISITA_VER_TODAS','VISITA_EJECUTAR','REPORTE_VER')")
    public VisitaDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('VISITA_CREAR')")
    public VisitaDto crear(@Valid @RequestBody VisitaRequest request, HttpServletRequest http) {
        return service.crear(request, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('VISITA_EDITAR')")
    public VisitaDto actualizar(@PathVariable Long id, @Valid @RequestBody VisitaRequest request,
                                HttpServletRequest http) {
        return service.actualizar(id, request, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAuthority('VISITA_CANCELAR')")
    public VisitaDto cancelar(@PathVariable Long id, @Valid @RequestBody CancelarRequest request,
                              HttpServletRequest http) {
        return service.cancelar(id, request.motivo(), SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PostMapping("/{id}/ingreso")
    @PreAuthorize("hasAuthority('VISITA_EJECUTAR')")
    public VisitaDto ingreso(@PathVariable Long id, @RequestBody(required = false) MarcacionRequest request,
                             HttpServletRequest http) {
        return service.registrarIngreso(id, request, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PostMapping("/{id}/egreso")
    @PreAuthorize("hasAuthority('VISITA_EJECUTAR')")
    public VisitaDto egreso(@PathVariable Long id, @RequestBody(required = false) MarcacionRequest request,
                            HttpServletRequest http) {
        return service.registrarEgreso(id, request, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PostMapping("/{id}/evidencias")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('VISITA_EJECUTAR')")
    public EvidenciaDto evidencia(@PathVariable Long id, @Valid @RequestBody EvidenciaRequest request,
                                  HttpServletRequest http) {
        return service.agregarComentario(id, request, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PostMapping(value = "/{id}/evidencias/archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('VISITA_EJECUTAR')")
    public EvidenciaDto archivo(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo,
                                HttpServletRequest http) {
        return service.agregarArchivo(id, archivo, SecurityUtils.actual(), RequestUtils.ip(http));
    }

    @PostMapping("/{id}/reporte/reenviar")
    @PreAuthorize("hasAnyAuthority('REPORTE_VER','VISITA_VER_TODAS')")
    public VisitaDto reenviar(@PathVariable Long id, HttpServletRequest http) {
        return service.reenviarReporte(id, SecurityUtils.actual(), RequestUtils.ip(http));
    }
}
