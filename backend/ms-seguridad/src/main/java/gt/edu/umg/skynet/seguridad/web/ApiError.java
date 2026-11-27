package gt.edu.umg.skynet.seguridad.web;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(LocalDateTime timestamp, int status, String error, String mensaje,
                       String path, List<String> detalles) {
}
