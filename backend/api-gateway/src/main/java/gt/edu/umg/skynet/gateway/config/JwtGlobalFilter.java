package gt.edu.umg.skynet.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Puerta de entrada unica (REQ-001, RNF-02): valida la firma del JWT antes de
 * enrutar la peticion y rechaza las solicitudes sin token. Cada microservicio
 * vuelve a validar el token y aplica sus propios permisos.
 */
@Component
public class JwtGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtGlobalFilter.class);
    private static final List<String> PUBLICAS = List.of(
            "/api/auth/login",
            "/api/configuracion/publica",
            "/actuator/health");

    private final SecretKey clave;

    public JwtGlobalFilter(@Value("${app.jwt.secret}") String secreto) {
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("El secreto JWT debe tener al menos 32 bytes (JWT_SECRET)");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        if (HttpMethod.OPTIONS.equals(request.getMethod()) || esPublica(path)) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return rechazar(exchange, "Debe iniciar sesion para acceder a este recurso");
        }
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build()
                    .parseSignedClaims(header.substring(7).trim()).getPayload();
            ServerHttpRequest enriquecida = request.mutate()
                    .header("X-Usuario-Id", String.valueOf(claims.get("uid")))
                    .header("X-Usuario-Rol", String.valueOf(claims.get("rol")))
                    .build();
            return chain.filter(exchange.mutate().request(enriquecida).build());
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Token rechazado en el gateway: {}", ex.getMessage());
            return rechazar(exchange, "Su sesion expiro o el token no es valido");
        }
    }

    private boolean esPublica(String path) {
        return PUBLICAS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> rechazar(ServerWebExchange exchange, String mensaje) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String cuerpo = "{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":401,"
                + "\"error\":\"No autenticado\",\"mensaje\":\"" + mensaje + "\","
                + "\"path\":\"" + exchange.getRequest().getPath().value() + "\",\"detalles\":[]}";
        DataBuffer buffer = exchange.getResponse().bufferFactory()
                .wrap(cuerpo.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
