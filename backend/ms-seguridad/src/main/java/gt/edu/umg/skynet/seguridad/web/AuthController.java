package gt.edu.umg.skynet.seguridad.web;

import gt.edu.umg.skynet.seguridad.dto.CambiarPasswordRequest;
import gt.edu.umg.skynet.seguridad.dto.LoginRequest;
import gt.edu.umg.skynet.seguridad.dto.LoginResponse;
import gt.edu.umg.skynet.seguridad.dto.UsuarioDto;
import gt.edu.umg.skynet.seguridad.security.RequestUtils;
import gt.edu.umg.skynet.seguridad.security.SecurityUtils;
import gt.edu.umg.skynet.seguridad.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return authService.login(request, RequestUtils.ip(http));
    }

    @GetMapping("/me")
    public UsuarioDto me() {
        return authService.perfil(SecurityUtils.actual().username());
    }

    @PostMapping("/cambiar-password")
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request,
                                                HttpServletRequest http) {
        authService.cambiarPassword(SecurityUtils.actual().username(), request, RequestUtils.ip(http));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest http) {
        authService.registrarLogout(SecurityUtils.actual().username(), RequestUtils.ip(http));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
