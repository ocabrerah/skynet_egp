package gt.edu.umg.skynet.clientes.service;

import gt.edu.umg.skynet.clientes.client.AuditoriaClient;
import gt.edu.umg.skynet.clientes.domain.TipoCliente;
import gt.edu.umg.skynet.clientes.dto.TipoClienteDto;
import gt.edu.umg.skynet.clientes.dto.TipoClienteRequest;
import gt.edu.umg.skynet.clientes.error.ConflictoException;
import gt.edu.umg.skynet.clientes.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.clientes.error.ReglaNegocioException;
import gt.edu.umg.skynet.clientes.repo.ClienteRepository;
import gt.edu.umg.skynet.clientes.repo.TipoClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoClienteService {

    private final TipoClienteRepository repository;
    private final ClienteRepository clienteRepository;
    private final AuditoriaClient auditoria;

    public TipoClienteService(TipoClienteRepository repository, ClienteRepository clienteRepository,
                              AuditoriaClient auditoria) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<TipoClienteDto> listar() {
        return repository.findAllByOrderByNombreAsc().stream().map(TipoClienteDto::from).toList();
    }

    @Transactional
    public TipoClienteDto crear(TipoClienteRequest request, Long actorId, String actorNombre, String ip) {
        if (repository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ConflictoException("Ya existe un tipo de cliente con ese nombre");
        }
        TipoCliente tipo = new TipoCliente();
        tipo.setNombre(request.nombre().trim());
        tipo.setActivo(request.activo() == null || request.activo());
        repository.save(tipo);
        auditoria.registrar(actorId, actorNombre, "CREAR", "TIPO_CLIENTE", tipo.getId(),
                "Tipo de cliente creado: " + tipo.getNombre(), ip);
        return TipoClienteDto.from(tipo);
    }

    @Transactional
    public TipoClienteDto actualizar(Long id, TipoClienteRequest request, Long actorId,
                                     String actorNombre, String ip) {
        TipoCliente tipo = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de cliente no encontrado"));
        if (repository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new ConflictoException("Ya existe un tipo de cliente con ese nombre");
        }
        tipo.setNombre(request.nombre().trim());
        if (request.activo() != null) {
            tipo.setActivo(request.activo());
        }
        repository.save(tipo);
        auditoria.registrar(actorId, actorNombre, "EDITAR", "TIPO_CLIENTE", tipo.getId(),
                "Tipo de cliente actualizado: " + tipo.getNombre(), ip);
        return TipoClienteDto.from(tipo);
    }

    @Transactional
    public void cambiarEstado(Long id, boolean activo, Long actorId, String actorNombre, String ip) {
        TipoCliente tipo = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de cliente no encontrado"));
        if (!activo && clienteRepository.countByTipoClienteIdAndActivoTrue(id) > 0) {
            throw new ReglaNegocioException("No se puede inactivar un tipo de cliente con clientes activos");
        }
        tipo.setActivo(activo);
        repository.save(tipo);
        auditoria.registrar(actorId, actorNombre, activo ? "ACTIVAR" : "DESACTIVAR", "TIPO_CLIENTE",
                tipo.getId(), "Estado cambiado para " + tipo.getNombre(), ip);
    }
}
