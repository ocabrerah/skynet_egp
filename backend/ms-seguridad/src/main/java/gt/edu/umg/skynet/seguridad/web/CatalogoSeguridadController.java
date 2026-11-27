package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.PermisoDto;
import gt.edu.umg.skynet.seguridad.dto.RolDto;
import gt.edu.umg.skynet.seguridad.repo.PermisoRepository;
import gt.edu.umg.skynet.seguridad.repo.RolRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogoSeguridadController {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;

    public CatalogoSeguridadController(RolRepository rolRepository, PermisoRepository permisoRepository) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('ROL_VER') or hasAuthority('USUARIO_VER')")
    public List<RolDto> roles() {
        return rolRepository.findAllByOrderByIdAsc().stream().map(RolDto::from).toList();
    }

    @GetMapping("/permisos")
    @PreAuthorize("hasAuthority('ROL_VER') or hasAuthority('USUARIO_VER')")
    public List<PermisoDto> permisos() {
        return permisoRepository.findAllByOrderByCodigoAsc().stream().map(PermisoDto::from).toList();
    }
}
