package gt.edu.umg.skynet.seguridad.web;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

    public static <E, D> PageResponse<D> de(Page<E> page, Function<E, D> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    public static <D> PageResponse<D> de(List<D> contenido, int pagina, int tamano, long total) {
        int paginas = tamano == 0 ? 0 : (int) Math.ceil((double) total / tamano);
        return new PageResponse<>(contenido, pagina, tamano, total, paginas);
    }
}
