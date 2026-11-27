package gt.edu.umg.skynet.visitas.web;

import gt.edu.umg.skynet.visitas.dto.VisitaDto;
import gt.edu.umg.skynet.visitas.service.VisitaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints internos consumidos por ms-reportes (protegidos con X-Internal-Key).
 */
@RestController
@RequestMapping("/internal/visitas")
public class InternalVisitaController {

    private final VisitaService service;

    public InternalVisitaController(VisitaService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public VisitaDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping
    public List<VisitaDto> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId) {
        return service.listarParaReporte(desde, hasta, estadoId, tecnicoId, clienteId);
    }
}
