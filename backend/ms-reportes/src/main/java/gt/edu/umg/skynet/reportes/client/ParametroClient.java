package gt.edu.umg.skynet.reportes.client;

import gt.edu.umg.skynet.reportes.dto.ParametroDto;
import gt.edu.umg.skynet.reportes.security.InternalKeyFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/** Lee los parametros del sistema (empresa, plantilla de correo) desde ms-seguridad. */
@Component
public class ParametroClient {

    private static final Logger log = LoggerFactory.getLogger(ParametroClient.class);
    private final RestClient restClient;

    public ParametroClient(RestClient.Builder builder,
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

    public Optional<String> valor(String clave) {
        try {
            ParametroDto dto = restClient.get().uri("/internal/parametros/{clave}", clave)
                    .retrieve().body(ParametroDto.class);
            return dto == null ? Optional.empty() : Optional.ofNullable(dto.valor());
        } catch (Exception ex) {
            log.warn("No se pudo leer el parametro {}: {}", clave, ex.getMessage());
            return Optional.empty();
        }
    }
}
