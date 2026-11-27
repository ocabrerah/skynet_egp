package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.ConfiguracionPublicaDto;
import gt.edu.umg.skynet.seguridad.dto.ParametroDto;
import gt.edu.umg.skynet.seguridad.dto.ParametroRequest;
import gt.edu.umg.skynet.seguridad.security.RequestUtils;
import gt.edu.umg.skynet.seguridad.security.SecurityUtils;
import gt.edu.umg.skynet.seguridad.security.UsuarioPrincipal;
import gt.edu.umg.skynet.seguridad.service.ParametroService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ParametroController {

    private final ParametroService parametroService;

    public ParametroController(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping("/parametros")
    @PreAuthorize("hasAuthority('PARAMETRO_VER')")
    public List<ParametroDto> listar() {
        return parametroService.listar();
    }

    @PutMapping("/parametros/{clave}")
    @PreAuthorize("hasAuthority('PARAMETRO_GESTIONAR')")
    public ParametroDto actualizar(@PathVariable String clave,
                                   @Valid @RequestBody ParametroRequest request,
                                   HttpServletRequest http) {
        UsuarioPrincipal actor = SecurityUtils.actual();
        return parametroService.actualizar(clave, request.valor(), actor.id(), actor.nombre(),
                RequestUtils.ip(http));
    }

    @GetMapping("/configuracion/publica")
    public ConfiguracionPublicaDto publica() {
        return parametroService.publica();
    }
}
