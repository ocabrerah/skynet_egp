package gt.edu.umg.skynet.clientes.service;

import gt.edu.umg.skynet.clientes.client.AuditoriaClient;
import gt.edu.umg.skynet.clientes.domain.Cliente;
import gt.edu.umg.skynet.clientes.domain.TipoCliente;
import gt.edu.umg.skynet.clientes.dto.ClienteDto;
import gt.edu.umg.skynet.clientes.dto.ClienteMapaDto;
import gt.edu.umg.skynet.clientes.dto.ClienteRequest;
import gt.edu.umg.skynet.clientes.dto.ClienteResumenDto;
import gt.edu.umg.skynet.clientes.error.ConflictoException;
import gt.edu.umg.skynet.clientes.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.clientes.error.ReglaNegocioException;
import gt.edu.umg.skynet.clientes.repo.ClienteRepository;
import gt.edu.umg.skynet.clientes.repo.TipoClienteRepository;
import gt.edu.umg.skynet.clientes.web.PageResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final TipoClienteRepository tipoClienteRepository;
    private final AuditoriaClient auditoria;

    public ClienteService(ClienteRepository clienteRepository,
                          TipoClienteRepository tipoClienteRepository,
                          AuditoriaClient auditoria) {
        this.clienteRepository = clienteRepository;
        this.tipoClienteRepository = tipoClienteRepository;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public PageResponse<ClienteDto> listar(String texto, Long tipoClienteId, Boolean activo,
                                           String departamento, int pagina, int tamano) {
        Specification<Cliente> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (texto != null && !texto.isBlank()) {
                String like = "%" + texto.trim().toLowerCase() + "%";
                filtros.add(cb.or(
                        cb.like(cb.lower(root.get("nombreRazonSocial")), like),
                        cb.like(cb.lower(root.get("nit")), like),
                        cb.like(cb.lower(root.get("email")), like),
                        cb.like(cb.lower(root.get("direccion")), like)));
            }
            if (tipoClienteId != null) {
                filtros.add(cb.equal(root.get("tipoCliente").get("id"), tipoClienteId));
            }
            if (activo != null) {
                filtros.add(cb.equal(root.get("activo"), activo));
            }
            if (departamento != null && !departamento.isBlank()) {
                filtros.add(cb.equal(cb.lower(root.get("departamento")), departamento.trim().toLowerCase()));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };

        int size = tamano <= 0 ? 10 : Math.min(tamano, 5000);
        Page<Cliente> page = clienteRepository.findAll(spec,
                PageRequest.of(Math.max(pagina, 0), size,
                        Sort.by(Sort.Direction.ASC, "nombreRazonSocial")));
        return PageResponse.de(page, ClienteDto::from);
    }

    @Transactional(readOnly = true)
    public ClienteDto obtener(Long id) {
        return ClienteDto.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteMapaDto> mapa() {
        return clienteRepository.findByActivoTrueOrderByNombreRazonSocialAsc()
                .stream().map(ClienteMapaDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ClienteResumenDto> resumen(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return clienteRepository.findAllById(ids).stream().map(ClienteResumenDto::from).toList();
    }

    @Transactional(readOnly = true)
    public long totalActivos() {
        return clienteRepository.countByActivoTrue();
    }

    @Transactional
    public ClienteDto crear(ClienteRequest request, Long actorId, String actorNombre, String ip) {
        String nit = normalizarNit(request.nit());
        if (clienteRepository.existsByNitIgnoreCase(nit)) {
            throw new ConflictoException("Ya existe un cliente con el NIT " + nit);
        }
        Cliente cliente = new Cliente();
        aplicar(cliente, request, nit);
        cliente.setActivo(request.activo() == null || request.activo());
        cliente.setFechaCreacion(LocalDateTime.now());
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);

        auditoria.registrar(actorId, actorNombre, "CREAR", "CLIENTE", cliente.getId(),
                "Cliente creado: " + cliente.getNombreRazonSocial() + " (NIT " + nit + ")", ip);
        return ClienteDto.from(cliente);
    }

    @Transactional
    public ClienteDto actualizar(Long id, ClienteRequest request, Long actorId, String actorNombre, String ip) {
        Cliente cliente = buscar(id);
        String nit = normalizarNit(request.nit());
        if (clienteRepository.existsByNitIgnoreCaseAndIdNot(nit, id)) {
            throw new ConflictoException("Ya existe otro cliente con el NIT " + nit);
        }
        aplicar(cliente, request, nit);
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);

        auditoria.registrar(actorId, actorNombre, "EDITAR", "CLIENTE", cliente.getId(),
                "Cliente actualizado: " + cliente.getNombreRazonSocial(), ip);
        return ClienteDto.from(cliente);
    }

    /**
     * RN-01: un cliente nunca se elimina fisicamente, solo se marca inactivo.
     */
    @Transactional
    public void eliminarLogico(Long id, Long actorId, String actorNombre, String ip) {
        Cliente cliente = buscar(id);
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("El cliente ya se encuentra dado de baja");
        }
        cliente.setActivo(false);
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);

        auditoria.registrar(actorId, actorNombre, "ELIMINAR_LOGICO", "CLIENTE", cliente.getId(),
                "Cliente dado de baja logica: " + cliente.getNombreRazonSocial(), ip);
    }

    @Transactional
    public ClienteDto reactivar(Long id, Long actorId, String actorNombre, String ip) {
        Cliente cliente = buscar(id);
        cliente.setActivo(true);
        cliente.setFechaActualizacion(LocalDateTime.now());
        clienteRepository.save(cliente);
        auditoria.registrar(actorId, actorNombre, "REACTIVAR", "CLIENTE", cliente.getId(),
                "Cliente reactivado: " + cliente.getNombreRazonSocial(), ip);
        return ClienteDto.from(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + id));
    }

    private void aplicar(Cliente cliente, ClienteRequest request, String nit) {
        TipoCliente tipo = tipoClienteRepository.findById(request.tipoClienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de cliente no encontrado"));
        if (!tipo.isActivo()) {
            throw new ReglaNegocioException("El tipo de cliente seleccionado esta inactivo");
        }
        cliente.setNombreRazonSocial(request.nombreRazonSocial().trim());
        cliente.setNit(nit);
        cliente.setDireccion(recortar(request.direccion()));
        cliente.setTelefono(recortar(request.telefono()));
        cliente.setEmail(request.email() == null ? null : request.email().trim().toLowerCase());
        cliente.setLatitud(request.latitud());
        cliente.setLongitud(request.longitud());
        cliente.setTipoCliente(tipo);
        cliente.setDepartamento(recortar(request.departamento()));
        cliente.setMunicipio(recortar(request.municipio()));
        if (request.activo() != null) {
            cliente.setActivo(request.activo());
        }
    }

    private String normalizarNit(String nit) {
        return nit == null ? "" : nit.trim().toUpperCase();
    }

    private String recortar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
