package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.CambioEstadoRequest;
import gt.edu.umg.skynet.seguridad.dto.ResetPasswordRequest;
import gt.edu.umg.skynet.seguridad.dto.UsuarioDto;
import gt.edu.umg.skynet.seguridad.dto.UsuarioRequest;
import gt.edu.umg.skynet.seguridad.security.RequestUtils;
import gt.edu.umg.skynet.seguridad.security.SecurityUtils;
import gt.edu.umg.skynet.seguridad.security.UsuarioPrincipal;
import gt.edu.umg.skynet.seguridad.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USUARIO_VER')")
    public PageResponse<UsuarioDto> listar(@RequestParam(required = false) String texto,
                                           @RequestParam(required = false) Long rolId,
                                           @RequestParam(required = false) Boolean activo,
                                           @RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "10") int tamano) {
        return usuarioService.listar(texto, rolId, activo, pagina, tamano);
    }

    @GetMapping("/tecnicos")
    @PreAuthorize("hasAnyAuthority('USUARIO_VER','VISITA_CREAR')")
    public List<UsuarioDto> tecnicos() {
        return usuarioService.tecnicos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USUARIO_VER')")
    public UsuarioDto obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USUARIO_GESTIONAR')")
    public ResponseEntity<UsuarioDto> crear(@Valid @RequestBody UsuarioRequest request, HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        UsuarioDto creado = usuarioService.crear(request, actor.id(), actor.nombre(), RequestUtils.ip(http));
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USUARIO_GESTIONAR')")
    public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request,
                                 HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return usuarioService.actualizar(id, request, actor.id(), actor.nombre(), RequestUtils.ip(http));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('USUARIO_GESTIONAR')")
    public UsuarioDto cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request,
                                    HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return usuarioService.cambiarEstado(id, request.activo(), actor.id(), actor.nombre(),
                RequestUtils.ip(http));
    }

    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('USUARIO_GESTIONAR')")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id,
                                              @Valid @RequestBody ResetPasswordRequest request,
                                              HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        usuarioService.resetPassword(id, request.nueva(), request.forzarCambio(), actor.id(),
                actor.nombre(), RequestUtils.ip(http));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
