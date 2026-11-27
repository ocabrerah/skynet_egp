package gt.edu.umg.skynet.reportes.security;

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
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Valida el token JWT y reconstruye las autoridades desde sus claims
 * (rol + permisos). El token es firmado por ms-seguridad y verificado aqui
 * con el mismo secreto (RNF-02, RNF-03).
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parsear(header.substring(7).trim());
                String rol = claims.get("rol", String.class);
                Long uid = claims.get("uid", Number.class) == null
                        ? null : claims.get("uid", Number.class).longValue();
                String nombre = claims.get("nombre", String.class);
                Object permisosClaim = claims.get("permisos");
                List<String> permisos = permisosClaim instanceof List<?> lista
                        ? lista.stream().map(String::valueOf).toList()
                        : List.of();

                List<GrantedAuthority> autoridades = new ArrayList<>();
                if (rol != null) {
                    autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));
                }
                permisos.forEach(p -> autoridades.add(new SimpleGrantedAuthority(p)));

                UsuarioPrincipal principal = new UsuarioPrincipal(uid, claims.getSubject(), nombre, rol);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(principal, null, autoridades);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
                log.debug("Token JWT invalido: {}", ex.getMessage());
            }
        }
        chain.doFilter(request, response);
    }
}
