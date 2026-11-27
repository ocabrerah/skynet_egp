package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.error.ReglaNegocioException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Guarda las evidencias fotograficas en disco con un nombre aleatorio
 * (RNF-09: nunca se usa el nombre original del archivo).
 */
@Component
public class EvidenciaStorage {

    private static final Set<String> PERMITIDOS = Set.of(
            "image/jpeg", "image/png", "image/webp", "application/pdf");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path carpeta;

    public EvidenciaStorage(@Value("${app.storage.evidencias}") String ruta) {
        this.carpeta = Paths.get(ruta).toAbsolutePath().normalize();
    }

    @PostConstruct
    void preparar() throws IOException {
        Files.createDirectories(carpeta);
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("El archivo de evidencia esta vacio");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new ReglaNegocioException("La evidencia no puede superar 5 MB");
        }
        String contentType = archivo.getContentType() == null
                ? "" : archivo.getContentType().toLowerCase(Locale.ROOT);
        if (!PERMITIDOS.contains(contentType)) {
            throw new ReglaNegocioException("Solo se permiten imagenes JPG, PNG, WEBP o archivos PDF");
        }
        String extension = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "application/pdf" -> ".pdf";
            default -> ".jpg";
        };
        String nombre = UUID.randomUUID().toString().replace("-", "") + extension;
        try {
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ReglaNegocioException("No se pudo guardar la evidencia: " + ex.getMessage());
        }
        return nombre;
    }

    public Path ubicar(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains("/") || nombre.contains("\\")
                || nombre.contains("..")) {
            throw new ReglaNegocioException("Nombre de archivo invalido");
        }
        Path archivo = carpeta.resolve(nombre).normalize();
        if (!archivo.startsWith(carpeta) || !Files.exists(archivo)) {
            throw new gt.edu.umg.skynet.visitas.error.RecursoNoEncontradoException("Evidencia no encontrada");
        }
        return archivo;
    }
}
