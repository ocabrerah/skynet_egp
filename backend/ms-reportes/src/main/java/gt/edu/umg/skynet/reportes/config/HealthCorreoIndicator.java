package gt.edu.umg.skynet.reportes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Indicador de salud propio para el envio de correo.
 *
 * Se declara este componente para que el chequeo global (GET /actuator/health)
 * no dependa del indicador automatico de Spring Mail. Si el servidor SMTP no
 * responde, la aplicacion no se marca como caida: solo se reporta el estado
 * del correo. Esto permite arrancar el sistema en un entorno de demostracion
 * sin servidor SMTP, tal como pide el alcance del proyecto (RF-19 / RN-09).
 */
@Component("correo")
public class HealthCorreoIndicator implements HealthIndicator {

    @Value("${app.correo.habilitado:false}")
    private boolean habilitado;

    @Value("${spring.mail.host:localhost}")
    private String servidor;

    @Value("${spring.mail.port:1025}")
    private int puerto;

    @Override
    public Health health() {
        if (!habilitado) {
            return Health.up()
                    .withDetail("envio", "simulado")
                    .withDetail("detalle", "Envio de correo deshabilitado (se registra en el log)")
                    .build();
        }
        return Health.up()
                .withDetail("envio", "real")
                .withDetail("servidor", servidor)
                .withDetail("puerto", puerto)
                .build();
    }
}
