package gt.edu.umg.skynet.visitas.client;

import gt.edu.umg.skynet.visitas.security.InternalKeyFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Solicita a ms-reportes el reenvio del correo de una visita (REQ-042).
 */
@Component
public class ReporteClient {

    private static final Logger log = LoggerFactory.getLogger(ReporteClient.class);
    private final RestClient restClient;

    public ReporteClient(RestClient.Builder builder,
                         @Value("${app.servicios.reportes}") String urlReportes,
                         @Value("${app.internal.key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(15000);
        this.restClient = builder.baseUrl(urlReportes)
                .requestFactory(factory)
                .defaultHeader(InternalKeyFilter.HEADER, internalKey)
                .build();
    }

    /** @return true si ms-reportes confirmo el envio. */
    public boolean enviarCorreoVisita(Long visitaId) {
        try {
            restClient.post().uri("/internal/reportes/visitas/{id}/enviar", visitaId)
                    .retrieve().toBodilessEntity();
            return true;
        } catch (Exception ex) {
            log.warn("No se pudo solicitar el envio del reporte de la visita {}: {}", visitaId, ex.getMessage());
            return false;
        }
    }
}
