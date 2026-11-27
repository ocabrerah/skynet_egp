package gt.edu.umg.skynet.reportes.web;

import gt.edu.umg.skynet.reportes.dto.EnvioResultado;
import gt.edu.umg.skynet.reportes.service.ReporteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Envio automatico invocado por ms-visitas al registrar el egreso.
 * Protegido con X-Internal-Key.
 */
@RestController
@RequestMapping("/internal/reportes")
public class InternalReporteController {

    private final ReporteService service;

    public InternalReporteController(ReporteService service) {
        this.service = service;
    }

    @PostMapping("/visitas/{id}/enviar")
    public ResponseEntity<EnvioResultado> enviar(@PathVariable Long id) {
        EnvioResultado resultado = service.enviarReporteVisita(id);
        return resultado.enviado()
                ? ResponseEntity.ok(resultado)
                : ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(resultado);
    }
}
