package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.Usuario;
import gt.edu.umg.skynet.seguridad.dto.CambiarPasswordRequest;
import gt.edu.umg.skynet.seguridad.dto.LoginRequest;
import gt.edu.umg.skynet.seguridad.dto.LoginResponse;
import gt.edu.umg.skynet.seguridad.dto.UsuarioDto;
import gt.edu.umg.skynet.seguridad.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.seguridad.error.ReglaNegocioException;
import gt.edu.umg.skynet.seguridad.repo.UsuarioRepository;
import gt.edu.umg.skynet.seguridad.security.JwtService;
import gt.edu.umg.skynet.seguridad.security.PasswordPolicy;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final BitacoraService bitacoraService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, BitacoraService bitacoraService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.bitacoraService = bitacoraService;
    }

    public LoginResponse login(LoginRequest request, String ip) {
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(request.username()).orElse(null);

        if (usuario == null) {
            bitacoraService.registrarLogin(null, request.username(), null, ip, false,
                    "Usuario o contrasena invalidos");
            throw new BadCredentialsException("Usuario o contrasena invalidos");
        }
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            bitacoraService.registrarLogin(usuario.getId(), usuario.getUsername(),
                    usuario.getRol().getNombre(), ip, false, "Usuario o contrasena invalidos");
            throw new BadCredentialsException("Usuario o contrasena invalidos");
        }
        if (!usuario.isActivo()) {
            bitacoraService.registrarLogin(usuario.getId(), usuario.getUsername(),
                    usuario.getRol().getNombre(), ip, false, "Usuario inactivo");
            throw new ReglaNegocioException("El usuario esta inactivo. Contacte al administrador");
        }

        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        String token = jwtService.generar(usuario);
        bitacoraService.registrarLogin(usuario.getId(), usuario.getUsername(),
                usuario.getRol().getNombre(), ip, true, "Inicio de sesion correcto");

        return new LoginResponse(token, "Bearer", jwtService.getSegundosExpiracion(), UsuarioDto.from(usuario));
    }

    public UsuarioDto perfil(String username) {
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return UsuarioDto.from(usuario);
    }

    public void cambiarPassword(String username, CambiarPasswordRequest request, String ip) {
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.actual(), usuario.getPasswordHash())) {
            throw new ReglaNegocioException("La contrasena actual no es correcta");
        }
        if (passwordEncoder.matches(request.nueva(), usuario.getPasswordHash())) {
            throw new ReglaNegocioException("La nueva contrasena debe ser diferente a la actual");
        }
        PasswordPolicy.validar(request.nueva());

        usuario.setPasswordHash(passwordEncoder.encode(request.nueva()));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);

        bitacoraService.registrarAuditoria(usuario.getId(), usuario.getNombre(), "CAMBIO_PASSWORD",
                "USUARIO", usuario.getId(), "El usuario cambio su contrasena", ip);
    }

    public void registrarLogout(String username, String ip) {
        usuarioRepository.findByUsernameIgnoreCase(username).ifPresent(u ->
                bitacoraService.registrarAuditoria(u.getId(), u.getNombre(), "LOGOUT", "USUARIO",
                        u.getId(), "Cierre de sesion", ip));
    }
}
