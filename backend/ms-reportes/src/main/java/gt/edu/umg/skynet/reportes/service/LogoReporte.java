package gt.edu.umg.skynet.reportes.service;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

/** Carga el logo corporativo (resources/logo.png) para los reportes PDF y Excel. */
final class LogoReporte {

    private static final byte[] BYTES = cargar();

    private LogoReporte() {
    }

    /** Devuelve los bytes del logo o null si no existe. */
    static byte[] bytes() {
        return BYTES;
    }

    private static byte[] cargar() {
        try (InputStream in = new ClassPathResource("logo.png").getInputStream()) {
            return in.readAllBytes();
        } catch (IOException ex) {
            return null;
        }
    }
}