package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.Permiso;
import gt.edu.umg.skynet.seguridad.domain.Rol;
import gt.edu.umg.skynet.seguridad.domain.Usuario;
import gt.edu.umg.skynet.seguridad.dto.LoginRequest;
import gt.edu.umg.skynet.seguridad.dto.LoginResponse;
import gt.edu.umg.skynet.seguridad.repo.UsuarioRepository;
import gt.edu.umg.skynet.seguridad.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CP-02 y CP-07 (REQ-010 / REQ-013): login correcto que devuelve JWT y
 * registra la bitacora con usuario, rol e IP.
 */
class AuthServiceTest {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private BitacoraService bitacoraService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        bitacoraService = mock(BitacoraService.class);
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtService, bitacoraService);
    }

    private Usuario usuarioDemo() {
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("ADMINISTRADOR");
        rol.setPermisos(Set.of(new Permiso()));

        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Omar Cabrera");
        u.setUsername("admin");
        u.setEmail("admin@skynet.com.gt");
        u.setPasswordHash("$2b$10$hash");
        u.setRol(rol);
        u.setActivo(true);
        return u;
    }

    @Test
    @DisplayName("Login correcto devuelve token JWT y datos del usuario")
    void loginCorrectoDevuelveJwt() {
        Usuario u = usuarioDemo();
        when(usuarioRepository.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Admin2026!", u.getPasswordHash())).thenReturn(true);
        when(jwtService.generar(u)).thenReturn("eyJhbGciOiJIUzI1NiJ9.token.prueba");
        when(jwtService.getSegundosExpiracion()).thenReturn(3600L);

        LoginResponse respuesta = authService.login(new LoginRequest("admin", "Admin2026!"), "10.0.0.5");

        assertEquals("Bearer", respuesta.tipo());
        assertEquals("eyJhbGciOiJIUzI1NiJ9.token.prueba", respuesta.token());
        assertEquals(3600L, respuesta.expiraEn());
        assertEquals("admin", respuesta.usuario().username());
        assertEquals("ADMINISTRADOR", respuesta.usuario().rol());
        assertNotNull(u.getUltimoAcceso());

        ArgumentCaptor<Boolean> exitoso = ArgumentCaptor.forClass(Boolean.class);
        verify(bitacoraService).registrarLogin(eq(1L), eq("admin"), eq("ADMINISTRADOR"),
                eq("10.0.0.5"), exitoso.capture(), anyString());
        assertTrue(exitoso.getValue(), "El login exitoso debe registrarse en la bitacora");
    }

    @Test
    @DisplayName("Login con contrasena incorrecta lanza 401 y registra el intento fallido")
    void loginIncorrectoRegistraIntentoFallido() {
        Usuario u = usuarioDemo();
        when(usuarioRepository.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("mala", u.getPasswordHash())).thenReturn(false);

        BadCredentialsException ex = assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("admin", "mala"), "10.0.0.5"));

        assertTrue(ex.getMessage().contains("invalidos"));
        verify(jwtService, never()).generar(any());
        verify(bitacoraService).registrarLogin(eq(1L), eq("admin"), anyString(), eq("10.0.0.5"),
                eq(false), anyString());
    }

    @Test
    @DisplayName("Usuario inactivo no puede iniciar sesion")
    void usuarioInactivoNoIngresa() {
        Usuario u = usuarioDemo();
        u.setActivo(false);
        when(usuarioRepository.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Admin2026!", u.getPasswordHash())).thenReturn(true);

        assertThrows(gt.edu.umg.skynet.seguridad.error.ReglaNegocioException.class,
                () -> authService.login(new LoginRequest("admin", "Admin2026!"), "10.0.0.5"));
        verify(jwtService, never()).generar(any());
    }

    @Test
    @DisplayName("Usuario inexistente responde con credenciales invalidas sin revelar datos")
    void usuarioInexistente() {
        when(usuarioRepository.findByUsernameIgnoreCase("nadie")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("nadie", "Xxxx2026!"), "10.0.0.5"));
        verify(bitacoraService).registrarLogin(isNull(), eq("nadie"), isNull(), eq("10.0.0.5"),
                eq(false), anyString());
    }
}
