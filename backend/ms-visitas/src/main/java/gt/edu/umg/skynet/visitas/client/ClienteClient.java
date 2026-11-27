package gt.edu.umg.skynet.visitas.client;

import gt.edu.umg.skynet.visitas.dto.ClienteResumen;
import gt.edu.umg.skynet.visitas.dto.IdsRequest;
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
 * Comunicacion con ms-clientes. Si el servicio no responde, la visita sigue
 * funcionando y solo se muestra el nombre generico del cliente (tolerancia a fallos, RNF-05).
 */
@Component
public class ClienteClient {

    private static final Logger log = LoggerFactory.getLogger(ClienteClient.class);
    private final RestClient restClient;

    public ClienteClient(RestClient.Builder builder,
                         @Value("${app.servicios.clientes}") String urlClientes,
                         @Value("${app.internal.key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(urlClientes)
                .requestFactory(factory)
                .defaultHeader(InternalKeyFilter.HEADER, internalKey)
                .build();
    }

    public Map<Long, ClienteResumen> porLote(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        try {
            ClienteResumen[] lista = restClient.post()
                    .uri("/internal/clientes/batch")
                    .body(new IdsRequest(ids.stream().distinct().toList()))
                    .retrieve()
                    .body(ClienteResumen[].class);
            if (lista == null) {
                return Map.of();
            }
            return List.of(lista).stream()
                    .collect(Collectors.toMap(ClienteResumen::id, Function.identity(), (a, b) -> a));
        } catch (Exception ex) {
            log.warn("No se pudo consultar ms-clientes: {}", ex.getMessage());
            return Map.of();
        }
    }

    public Optional<ClienteResumen> obtener(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porLote(List.of(id)).get(id));
    }

    public long totalActivos() {
        try {
            Long total = restClient.get().uri("/internal/clientes/total-activos")
                    .retrieve().body(Long.class);
            return total == null ? 0 : total;
        } catch (Exception ex) {
            log.warn("No se pudo obtener el total de clientes activos: {}", ex.getMessage());
            return 0;
        }
    }
}
