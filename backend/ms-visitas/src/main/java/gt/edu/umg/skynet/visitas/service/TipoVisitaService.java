package gt.edu.umg.skynet.visitas.service;

import gt.edu.umg.skynet.visitas.domain.TipoVisita;
import gt.edu.umg.skynet.visitas.dto.TipoVisitaDto;
import gt.edu.umg.skynet.visitas.dto.TipoVisitaRequest;
import gt.edu.umg.skynet.visitas.error.ConflictoException;
import gt.edu.umg.skynet.visitas.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.visitas.repo.TipoVisitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Catalogo de tipos de visita (REQ-031). */
@Service
@Transactional
public class TipoVisitaService {

    private final TipoVisitaRepository repository;

    public TipoVisitaService(TipoVisitaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TipoVisitaDto> listar(boolean soloActivos) {
        List<TipoVisita> lista = soloActivos
                ? repository.findByActivoTrueOrderByNombreAsc()
                : repository.findAllByOrderByNombreAsc();
        return lista.stream().map(TipoVisitaDto::from).toList();
    }

    public TipoVisitaDto crear(TipoVisitaRequest request) {
        repository.findByNombreIgnoreCase(request.nombre().trim()).ifPresent(t -> {
            throw new ConflictoException("Ya existe un tipo de visita con ese nombre");
        });
        TipoVisita tipo = new TipoVisita();
        tipo.setNombre(request.nombre().trim());
        tipo.setActivo(request.activo() == null || request.activo());
        return TipoVisitaDto.from(repository.save(tipo));
    }

    public TipoVisitaDto actualizar(Long id, TipoVisitaRequest request) {
        TipoVisita tipo = obtenerEntidad(id);
        repository.findByNombreIgnoreCase(request.nombre().trim())
                .filter(t -> !t.getId().equals(id))
                .ifPresent(t -> {
                    throw new ConflictoException("Ya existe un tipo de visita con ese nombre");
                });
        tipo.setNombre(request.nombre().trim());
        if (request.activo() != null) {
            tipo.setActivo(request.activo());
        }
        return TipoVisitaDto.from(repository.save(tipo));
    }

    @Transactional(readOnly = true)
    public TipoVisita obtenerEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de visita no encontrado con id " + id));
    }
}
