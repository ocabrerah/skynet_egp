package gt.edu.umg.skynet.visitas.web;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(LocalDateTime timestamp, int status, String error, String mensaje,
                       String path, List<String> detalles) {
}
