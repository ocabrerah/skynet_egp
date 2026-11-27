package gt.edu.umg.skynet.seguridad.security;

import gt.edu.umg.skynet.seguridad.domain.Usuario;
import gt.edu.umg.skynet.seguridad.repo.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Valida el token JWT en cada peticion y carga los permisos vigentes del usuario
 * desde la base de datos (autorizacion RBAC, RF-02 / RNF-03).
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                Claims claims = jwtService.parsear(token);
                usuarioRepository.findByUsernameIgnoreCase(claims.getSubject())
                        .filter(Usuario::isActivo)
                        .ifPresent(usuario -> autenticar(request, usuario));
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
                log.debug("Token JWT invalido: {}", ex.getMessage());
            }
        }
        chain.doFilter(request, response);
    }

    private void autenticar(HttpServletRequest request, Usuario usuario) {
        List<GrantedAuthority> autoridades = new ArrayList<>();
        autoridades.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));
        usuario.getRol().getPermisos()
                .forEach(p -> autoridades.add(new SimpleGrantedAuthority(p.getCodigo())));

        UsuarioPrincipal principal = new UsuarioPrincipal(usuario.getId(), usuario.getUsername(),
                usuario.getNombre(), usuario.getRol().getNombre());

        UsernamePasswordAuthenticationToken autenticacion =
                new UsernamePasswordAuthenticationToken(principal, null, autoridades);
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
