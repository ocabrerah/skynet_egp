package gt.edu.umg.skynet.reportes.client;

import gt.edu.umg.skynet.reportes.dto.VisitaDto;
import gt.edu.umg.skynet.reportes.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.reportes.error.ReglaNegocioException;
import gt.edu.umg.skynet.reportes.security.InternalKeyFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Consulta visitas en ms-visitas usando el canal interno. */
@Component
public class VisitaClient {

    private final RestClient restClient;

    public VisitaClient(RestClient.Builder builder,
                        @Value("${app.servicios.visitas}") String urlVisitas,
                        @Value("${app.internal.key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(10000);
        this.restClient = builder.baseUrl(urlVisitas)
                .requestFactory(factory)
                .defaultHeader(InternalKeyFilter.HEADER, internalKey)
                .build();
    }

    public VisitaDto obtener(Long id) {
        try {
            VisitaDto visita = restClient.get().uri("/internal/visitas/{id}", id)
                    .retrieve().body(VisitaDto.class);
            if (visita == null) {
                throw new RecursoNoEncontradoException("Visita no encontrada con id " + id);
            }
            return visita;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("Visita no encontrada con id " + id);
        } catch (RecursoNoEncontradoException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ReglaNegocioException("No fue posible consultar la visita: " + ex.getMessage());
        }
    }

    public List<VisitaDto> listar(LocalDate desde, LocalDate hasta, Long estadoId, Long tecnicoId, Long clienteId) {
        try {
            UriComponentsBuilder uri = UriComponentsBuilder.fromPath("/internal/visitas");
            if (desde != null) {
                uri.queryParam("desde", desde);
            }
            if (hasta != null) {
                uri.queryParam("hasta", hasta);
            }
            if (estadoId != null) {
                uri.queryParam("estadoId", estadoId);
            }
            if (tecnicoId != null) {
                uri.queryParam("tecnicoId", tecnicoId);
            }
            if (clienteId != null) {
                uri.queryParam("clienteId", clienteId);
            }
            VisitaDto[] lista = restClient.get().uri(uri.build().toUriString())
                    .retrieve().body(VisitaDto[].class);
            return lista == null ? List.of() : Arrays.asList(lista);
        } catch (Exception ex) {
            throw new ReglaNegocioException("No fue posible consultar las visitas: " + ex.getMessage());
        }
    }
}
