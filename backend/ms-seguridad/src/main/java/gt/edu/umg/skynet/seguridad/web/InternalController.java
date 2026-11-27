package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.AuditoriaRequest;
import gt.edu.umg.skynet.seguridad.dto.IdsRequest;
import gt.edu.umg.skynet.seguridad.dto.ParametroDto;
import gt.edu.umg.skynet.seguridad.dto.UsuarioResumenDto;
import gt.edu.umg.skynet.seguridad.repo.ParametroSistemaRepository;
import gt.edu.umg.skynet.seguridad.repo.UsuarioRepository;
import gt.edu.umg.skynet.seguridad.service.BitacoraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de uso exclusivo entre microservicios. Se protegen con X-Internal-Key.
 */
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final BitacoraService bitacoraService;
    private final UsuarioRepository usuarioRepository;
    private final ParametroSistemaRepository parametroRepository;

    public InternalController(BitacoraService bitacoraService, UsuarioRepository usuarioRepository,
                              ParametroSistemaRepository parametroRepository) {
        this.bitacoraService = bitacoraService;
        this.usuarioRepository = usuarioRepository;
        this.parametroRepository = parametroRepository;
    }

    @PostMapping("/auditoria")
    public ResponseEntity<Void> auditar(@Valid @RequestBody AuditoriaRequest request) {
        bitacoraService.registrarAuditoria(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/parametros/{clave}")
    public ParametroDto parametro(@PathVariable String clave) {
        return parametroRepository.findByClave(clave)
                .map(ParametroDto::from)
                .orElseThrow(() -> new gt.edu.umg.skynet.seguridad.error.RecursoNoEncontradoException(
                        "Parametro no encontrado: " + clave));
    }

    @PostMapping("/usuarios/batch")
    public List<UsuarioResumenDto> usuarios(@RequestBody IdsRequest request) {
        if (request.ids() == null || request.ids().isEmpty()) {
            return List.of();
        }
        return usuarioRepository.findAllById(request.ids()).stream()
                .map(UsuarioResumenDto::from).toList();
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioResumenDto usuario(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResumenDto::from)
                .orElseThrow(() -> new gt.edu.umg.skynet.seguridad.error.RecursoNoEncontradoException(
                        "Usuario no encontrado con id " + id));
    }
}
