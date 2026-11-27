package gt.edu.umg.skynet.reportes.service;

import gt.edu.umg.skynet.reportes.client.ParametroClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parametros corporativos usados en reportes y correos, con cache de 60 segundos
 * para no golpear ms-seguridad en cada celda del PDF.
 */
@Service
public class ParametroService {

    private static final Duration VIGENCIA = Duration.ofSeconds(60);

    private final ParametroClient client;
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    public ParametroService(ParametroClient client) {
        this.client = client;
    }

    public String empresa() {
        return valor("empresa_nombre", "SkyNet S.A.");
    }

    public String direccion() {
        return valor("empresa_direccion", "Ciudad de Guatemala");
    }

    public String telefono() {
        return valor("empresa_telefono", "+502 2222-3344");
    }

    public String plantillaCorreo() {
        return valor("plantilla_correo_visita", PLANTILLA_POR_DEFECTO);
    }

    public String valor(String clave, String porDefecto) {
        Entrada entrada = cache.get(clave);
        if (entrada != null && entrada.vigente()) {
            return entrada.valor();
        }
        String valor = client.valor(clave).filter(v -> !v.isBlank()).orElse(porDefecto);
        cache.put(clave, new Entrada(valor, Instant.now()));
        return valor;
    }

    private record Entrada(String valor, Instant obtenido) {
        boolean vigente() {
            return obtenido.plus(VIGENCIA).isAfter(Instant.now());
        }
    }

    public static final String PLANTILLA_POR_DEFECTO = """
            <div style="font-family:Arial,Helvetica,sans-serif;color:#1f2937;max-width:600px">
              <h2 style="color:#0f4c81;margin-bottom:4px">Reporte de visita tecnica</h2>
              <p style="margin-top:0;color:#6b7280">{{empresa}}</p>
              <p>Estimado(a) <strong>{{cliente}}</strong>:</p>
              <p>Le informamos que la visita tecnica programada para el <strong>{{fecha}}</strong>
                 fue atendida por <strong>{{tecnico}}</strong> en horario {{hora_ingreso}} - {{hora_egreso}}.</p>
              <p><strong>Tipo de visita:</strong> {{tipo_visita}}<br/>
                 <strong>Direccion:</strong> {{direccion}}</p>
              <p><strong>Detalle del servicio:</strong><br/>{{observaciones}}</p>
              <p>Adjuntamos el reporte en formato PDF para su archivo.</p>
              <p>Atentamente,<br/><strong>{{empresa}}</strong><br/>Telefono: {{telefono}}</p>
            </div>
            """;
}
