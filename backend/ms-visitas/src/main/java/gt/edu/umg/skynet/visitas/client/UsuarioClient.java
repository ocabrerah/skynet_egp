package gt.edu.umg.skynet.visitas.client;

import gt.edu.umg.skynet.visitas.dto.IdsRequest;
import gt.edu.umg.skynet.visitas.dto.UsuarioResumen;
import gt.edu.umg.skynet.visitas.security.InternalKeyFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Comunicacion con ms-seguridad para resolver nombres y roles de tecnicos.
 */
@Component
public class UsuarioClient {

    private static final Logger log = LoggerFactory.getLogger(UsuarioClient.class);
    private final RestClient restClient;

    public UsuarioClient(RestClient.Builder builder,
                         @Value("${app.servicios.seguridad}") String urlSeguridad,
                         @Value("${app.internal.key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(urlSeguridad)
                .requestFactory(factory)
                .defaultHeader(InternalKeyFilter.HEADER, internalKey)
                .build();
    }

    public Map<Long, UsuarioResumen> porLote(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        try {
            UsuarioResumen[] lista = restClient.post()
                    .uri("/internal/usuarios/batch")
                    .body(new IdsRequest(ids.stream().distinct().toList()))
                    .retrieve()
                    .body(UsuarioResumen[].class);
            if (lista == null) {
                return Map.of();
            }
            return List.of(lista).stream()
                    .collect(Collectors.toMap(UsuarioResumen::id, Function.identity(), (a, b) -> a));
        } catch (Exception ex) {
            log.warn("No se pudo consultar ms-seguridad: {}", ex.getMessage());
            return Map.of();
        }
    }

    public Optional<UsuarioResumen> obtener(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porLote(List.of(id)).get(id));
    }
}
