package gt.edu.umg.skynet.clientes.web;

import gt.edu.umg.skynet.clientes.dto.ClienteResumenDto;
import gt.edu.umg.skynet.clientes.dto.IdsRequest;
import gt.edu.umg.skynet.clientes.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.clientes.repo.ClienteRepository;
import gt.edu.umg.skynet.clientes.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints internos consumidos por ms-visitas y ms-reportes.
 */
@RestController
@RequestMapping("/internal/clientes")
public class InternalClienteController {

    private final ClienteService clienteService;
    private final ClienteRepository clienteRepository;

    public InternalClienteController(ClienteService clienteService, ClienteRepository clienteRepository) {
        this.clienteService = clienteService;
        this.clienteRepository = clienteRepository;
    }

    @PostMapping("/batch")
    public List<ClienteResumenDto> batch(@Valid @RequestBody IdsRequest request) {
        return clienteService.resumen(request.ids());
    }

    @GetMapping("/lista")
    public List<ClienteResumenDto> lista(@RequestParam(defaultValue = "false") boolean soloActivos) {
        return clienteRepository.findAll(org.springframework.data.domain.Sort.by("nombreRazonSocial")).stream()
                .filter(c -> !soloActivos || c.isActivo())
                .map(ClienteResumenDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ClienteResumenDto obtener(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map(ClienteResumenDto::from)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + id));
    }

    @GetMapping("/total-activos")
    public long totalActivos() {
        return clienteService.totalActivos();
    }
}
