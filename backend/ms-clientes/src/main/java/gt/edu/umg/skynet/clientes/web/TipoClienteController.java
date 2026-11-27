package gt.edu.umg.skynet.clientes.web;

import gt.edu.umg.skynet.clientes.dto.TipoClienteDto;
import gt.edu.umg.skynet.clientes.dto.TipoClienteRequest;
import gt.edu.umg.skynet.clientes.security.RequestUtils;
import gt.edu.umg.skynet.clientes.security.SecurityUtils;
import gt.edu.umg.skynet.clientes.security.UsuarioPrincipal;
import gt.edu.umg.skynet.clientes.service.TipoClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tipos-cliente")
public class TipoClienteController {

    private final TipoClienteService service;

    public TipoClienteController(TipoClienteService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('CLIENTE_VER','CATALOGO_VER')")
    public List<TipoClienteDto> listar() {
        return service.listar();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CATALOGO_GESTIONAR')")
    public ResponseEntity<TipoClienteDto> crear(@Valid @RequestBody TipoClienteRequest request,
                                                HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(request, actor.id(), actor.nombre(), RequestUtils.ip(http)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CATALOGO_GESTIONAR')")
    public TipoClienteDto actualizar(@PathVariable Long id, @Valid @RequestBody TipoClienteRequest request,
                                     HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return service.actualizar(id, request, actor.id(), actor.nombre(), RequestUtils.ip(http));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('CATALOGO_GESTIONAR')")
    public ResponseEntity<Void> estado(@PathVariable Long id, @RequestBody Map<String, Boolean> body,
                                       HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        service.cambiarEstado(id, Boolean.TRUE.equals(body.get("activo")), actor.id(),
                actor.nombre(), RequestUtils.ip(http));
        return ResponseEntity.noContent().build();
    }
}
