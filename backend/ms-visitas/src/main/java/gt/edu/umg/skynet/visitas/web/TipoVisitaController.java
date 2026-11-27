package gt.edu.umg.skynet.visitas.web;

import gt.edu.umg.skynet.visitas.dto.TipoVisitaDto;
import gt.edu.umg.skynet.visitas.dto.TipoVisitaRequest;
import gt.edu.umg.skynet.visitas.service.TipoVisitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Catalogo de tipos de visita (REQ-031). */
@RestController
@RequestMapping("/api/tipos-visita")
public class TipoVisitaController {

    private final TipoVisitaService service;

    public TipoVisitaController(TipoVisitaService service) {
        this.service = service;
    }

    @GetMapping
    public List<TipoVisitaDto> listar(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return service.listar(soloActivos);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CATALOGO_GESTIONAR')")
    public TipoVisitaDto crear(@Valid @RequestBody TipoVisitaRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CATALOGO_GESTIONAR')")
    public TipoVisitaDto actualizar(@PathVariable Long id, @Valid @RequestBody TipoVisitaRequest request) {
        return service.actualizar(id, request);
    }
}
