package gt.edu.umg.skynet.reportes.client;

import gt.edu.umg.skynet.reportes.dto.ClienteDto;
import gt.edu.umg.skynet.reportes.error.ReglaNegocioException;
import gt.edu.umg.skynet.reportes.security.InternalKeyFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

/** Consulta el catalogo de clientes en ms-clientes (canal interno). */
@Component
public class ClienteClient {

    private final RestClient restClient;

    public ClienteClient(RestClient.Builder builder,
                         @Value("${app.servicios.clientes}") String urlClientes,
                         @Value("${app.internal.key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(10000);
        this.restClient = builder.baseUrl(urlClientes)
                .requestFactory(factory)
                .defaultHeader(InternalKeyFilter.HEADER, internalKey)
                .build();
    }

    public List<ClienteDto> listar(boolean soloActivos) {
        try {
            ClienteDto[] lista = restClient.get()
                    .uri("/internal/clientes/lista?soloActivos={solo}", soloActivos)
                    .retrieve().body(ClienteDto[].class);
            return lista == null ? List.of() : Arrays.asList(lista);
        } catch (Exception ex) {
            throw new ReglaNegocioException("No fue posible consultar los clientes: " + ex.getMessage());
        }
    }
}
