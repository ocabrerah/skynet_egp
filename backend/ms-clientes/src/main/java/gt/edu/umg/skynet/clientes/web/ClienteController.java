package gt.edu.umg.skynet.clientes.web;

import gt.edu.umg.skynet.clientes.dto.ClienteDto;
import gt.edu.umg.skynet.clientes.dto.ClienteMapaDto;
import gt.edu.umg.skynet.clientes.dto.ClienteRequest;
import gt.edu.umg.skynet.clientes.security.RequestUtils;
import gt.edu.umg.skynet.clientes.security.SecurityUtils;
import gt.edu.umg.skynet.clientes.security.UsuarioPrincipal;
import gt.edu.umg.skynet.clientes.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLIENTE_VER')")
    public PageResponse<ClienteDto> listar(@RequestParam(required = false) String texto,
                                           @RequestParam(required = false) Long tipoClienteId,
                                           @RequestParam(required = false) Boolean activo,
                                           @RequestParam(required = false) String departamento,
                                           @RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "10") int tamano) {
        return clienteService.listar(texto, tipoClienteId, activo, departamento, pagina, tamano);
    }

    @GetMapping("/mapa")
    @PreAuthorize("hasAuthority('CLIENTE_VER')")
    public List<ClienteMapaDto> mapa() {
        return clienteService.mapa();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_VER')")
    public ClienteDto obtener(@PathVariable Long id) {
        return clienteService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CLIENTE_CREAR')")
    public ResponseEntity<ClienteDto> crear(@Valid @RequestBody ClienteRequest request,
                                            HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        ClienteDto creado = clienteService.crear(request, actor.id(), actor.nombre(), RequestUtils.ip(http));
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_EDITAR')")
    public ClienteDto actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request,
                                 HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return clienteService.actualizar(id, request, actor.id(), actor.nombre(), RequestUtils.ip(http));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTE_ELIMINAR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        clienteService.eliminarLogico(id, actor.id(), actor.nombre(), RequestUtils.ip(http));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivar")
    @PreAuthorize("hasAuthority('CLIENTE_ELIMINAR')")
    public ClienteDto reactivar(@PathVariable Long id, HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return clienteService.reactivar(id, actor.id(), actor.nombre(), RequestUtils.ip(http));
    }
}
