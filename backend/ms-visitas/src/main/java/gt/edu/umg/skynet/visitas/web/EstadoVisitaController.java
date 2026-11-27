package gt.edu.umg.skynet.visitas.web;

import gt.edu.umg.skynet.visitas.dto.EstadoVisitaDto;
import gt.edu.umg.skynet.visitas.repo.EstadoVisitaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catalogo de estados de visita (solo lectura). */
@RestController
@RequestMapping("/api/estados-visita")
public class EstadoVisitaController {

    private final EstadoVisitaRepository repository;

    public EstadoVisitaController(EstadoVisitaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<EstadoVisitaDto> listar() {
        return repository.findAllByOrderByIdAsc().stream().map(EstadoVisitaDto::from).toList();
    }
}
