package gt.edu.umg.skynet.reportes.client;

import gt.edu.umg.skynet.reportes.security.InternalKeyFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Registra la generacion y el envio de reportes en la bitacora central. */
@Component
public class AuditoriaClient {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaClient.class);
    private final RestClient restClient;

    public AuditoriaClient(RestClient.Builder builder,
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

    public void registrar(Long usuarioId, String usuarioNombre, String accion, String entidad,
                          Long entidadId, String detalle, String ip) {
        try {
            restClient.post().uri("/internal/auditoria")
                    .body(new AuditoriaRequest(usuarioId, usuarioNombre, accion, entidad, entidadId, detalle, ip))
                    .retrieve().toBodilessEntity();
        } catch (Exception ex) {
            log.warn("No se pudo registrar la auditoria: {}", ex.getMessage());
        }
    }

    public record AuditoriaRequest(Long usuarioId, String usuarioNombre, String accion, String entidad,
                                   Long entidadId, String detalle, String ip) {
    }
}
