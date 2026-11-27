package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.Rol;
import gt.edu.umg.skynet.seguridad.domain.Usuario;
import gt.edu.umg.skynet.seguridad.dto.UsuarioDto;
import gt.edu.umg.skynet.seguridad.dto.UsuarioRequest;
import gt.edu.umg.skynet.seguridad.error.ConflictoException;
import gt.edu.umg.skynet.seguridad.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.seguridad.error.ReglaNegocioException;
import gt.edu.umg.skynet.seguridad.repo.RolRepository;
import gt.edu.umg.skynet.seguridad.repo.UsuarioRepository;
import gt.edu.umg.skynet.seguridad.security.PasswordPolicy;
import gt.edu.umg.skynet.seguridad.web.PageResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final BitacoraService bitacoraService;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          PasswordEncoder passwordEncoder, BitacoraService bitacoraService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.bitacoraService = bitacoraService;
    }

    @Transactional(readOnly = true)
    public PageResponse<UsuarioDto> listar(String texto, Long rolId, Boolean activo, int pagina, int tamano) {
        Specification<Usuario> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (texto != null && !texto.isBlank()) {
                String like = "%" + texto.trim().toLowerCase() + "%";
                filtros.add(cb.or(
                        cb.like(cb.lower(root.get("nombre")), like),
                        cb.like(cb.lower(root.get("username")), like),
                        cb.like(cb.lower(root.get("email")), like)));
            }
            if (rolId != null) {
                filtros.add(cb.equal(root.get("rol").get("id"), rolId));
            }
            if (activo != null) {
                filtros.add(cb.equal(root.get("activo"), activo));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        Page<Usuario> page = usuarioRepository.findAll(spec,
                PageRequest.of(Math.max(pagina, 0), normalizarTamano(tamano), Sort.by(Sort.Direction.ASC, "id")));
        return PageResponse.de(page, UsuarioDto::from);
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(Long id) {
        return UsuarioDto.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> tecnicos() {
        return usuarioRepository.findByRolNombreAndActivoTrueOrderByNombreAsc("TECNICO")
                .stream().map(UsuarioDto::from).toList();
    }

    @Transactional
    public UsuarioDto crear(UsuarioRequest request, Long actorId, String actorNombre, String ip) {
        if (request.password() == null || request.password().isBlank()) {
            throw new ReglaNegocioException("La contrasena es obligatoria al crear un usuario");
        }
        PasswordPolicy.validar(request.password());
        if (usuarioRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ConflictoException("El nombre de usuario ya esta registrado");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictoException("El correo ya esta registrado");
        }

        Usuario usuario = new Usuario();
        aplicarDatos(usuario, request);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setActivo(request.activo() == null || request.activo());
        usuarioRepository.save(usuario);

        bitacoraService.registrarAuditoria(actorId, actorNombre, "CREAR", "USUARIO", usuario.getId(),
                "Usuario creado: " + usuario.getUsername() + " / rol " + usuario.getRol().getNombre(), ip);
        return UsuarioDto.from(usuario);
    }

    @Transactional
    public UsuarioDto actualizar(Long id, UsuarioRequest request, Long actorId, String actorNombre, String ip) {
        Usuario usuario = buscar(id);

        if (!usuario.getUsername().equalsIgnoreCase(request.username())
                && usuarioRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ConflictoException("El nombre de usuario ya esta registrado");
        }
        if (!usuario.getEmail().equalsIgnoreCase(request.email())
                && usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictoException("El correo ya esta registrado");
        }

        aplicarDatos(usuario, request);
        if (request.password() != null && !request.password().isBlank()) {
            PasswordPolicy.validar(request.password());
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        usuarioRepository.save(usuario);

        bitacoraService.registrarAuditoria(actorId, actorNombre, "EDITAR", "USUARIO", usuario.getId(),
                "Usuario actualizado: " + usuario.getUsername(), ip);
        return UsuarioDto.from(usuario);
    }

    @Transactional
    public UsuarioDto cambiarEstado(Long id, boolean activo, Long actorId, String actorNombre, String ip) {
        if (!activo && id.equals(actorId)) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta");
        }
        Usuario usuario = buscar(id);
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
        bitacoraService.registrarAuditoria(actorId, actorNombre, activo ? "ACTIVAR" : "DESACTIVAR",
                "USUARIO", usuario.getId(), "Estado de usuario cambiado a " + (activo ? "activo" : "inactivo"), ip);
        return UsuarioDto.from(usuario);
    }

    @Transactional
    public void resetPassword(Long id, String nueva, Boolean forzarCambio, Long actorId,
                              String actorNombre, String ip) {
        PasswordPolicy.validar(nueva);
        Usuario usuario = buscar(id);
        usuario.setPasswordHash(passwordEncoder.encode(nueva));
        usuario.setDebeCambiarPassword(forzarCambio == null || forzarCambio);
        usuarioRepository.save(usuario);
        bitacoraService.registrarAuditoria(actorId, actorNombre, "RESET_PASSWORD", "USUARIO", usuario.getId(),
                "Contrasena restablecida para " + usuario.getUsername(), ip);
    }

    private void aplicarDatos(Usuario usuario, UsuarioRequest request) {
        Rol rol = rolRepository.findById(request.rolId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado"));
        if (!rol.isActivo()) {
            throw new ReglaNegocioException("El rol seleccionado esta inactivo");
        }
        if (request.supervisorId() != null) {
            Usuario supervisor = usuarioRepository.findById(request.supervisorId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Supervisor no encontrado"));
            if (!"SUPERVISOR".equals(supervisor.getRol().getNombre())
                    && !"ADMINISTRADOR".equals(supervisor.getRol().getNombre())) {
                throw new ReglaNegocioException("El supervisor debe tener rol SUPERVISOR o ADMINISTRADOR");
            }
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setUsername(request.username().trim().toLowerCase());
        usuario.setRol(rol);
        usuario.setSupervisorId(request.supervisorId());
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id " + id));
    }

    private int normalizarTamano(int tamano) {
        if (tamano <= 0) return 10;
        return Math.min(tamano, 100);
    }
}
