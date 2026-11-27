package gt.edu.umg.skynet.visitas.web;

import gt.edu.umg.skynet.visitas.service.EvidenciaStorage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;

/** Descarga autenticada de los archivos de evidencia. */
@RestController
@RequestMapping("/api/evidencias")
public class EvidenciaController {

    private final EvidenciaStorage storage;

    public EvidenciaController(EvidenciaStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/{nombre}")
    public ResponseEntity<Resource> descargar(@PathVariable String nombre) throws Exception {
        Path archivo = storage.ubicar(nombre);
        String tipo = Files.probeContentType(archivo);
        MediaType mediaType = tipo != null ? MediaType.parseMediaType(tipo) : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombre + "\"")
                .body(new FileSystemResource(archivo));
    }
}
