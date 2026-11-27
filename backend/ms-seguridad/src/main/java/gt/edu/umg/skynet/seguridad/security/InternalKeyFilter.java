package gt.edu.umg.skynet.seguridad.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.umg.skynet.seguridad.web.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Protege los endpoints /internal/** usados para la comunicacion entre microservicios.
 */
public class InternalKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Internal-Key";

    private final String claveEsperada;
    private final ObjectMapper objectMapper;

    public InternalKeyFilter(String claveEsperada, ObjectMapper objectMapper) {
        this.claveEsperada = claveEsperada;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/internal/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String recibida = request.getHeader(HEADER);
        boolean valida = recibida != null && MessageDigest.isEqual(
                recibida.getBytes(StandardCharsets.UTF_8),
                claveEsperada.getBytes(StandardCharsets.UTF_8));
        if (!valida) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(), new ApiError(LocalDateTime.now(), 401,
                    "No autorizado", "Clave interna invalida", request.getRequestURI(), List.of()));
            return;
        }
        chain.doFilter(request, response);
    }
}
