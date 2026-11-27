package gt.edu.umg.skynet.clientes.service;

import gt.edu.umg.skynet.clientes.client.AuditoriaClient;
import gt.edu.umg.skynet.clientes.domain.Cliente;
import gt.edu.umg.skynet.clientes.domain.TipoCliente;
import gt.edu.umg.skynet.clientes.error.ReglaNegocioException;
import gt.edu.umg.skynet.clientes.repo.ClienteRepository;
import gt.edu.umg.skynet.clientes.repo.TipoClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CP-04 (REQ-020): la eliminacion de clientes es logica, nunca fisica (RN-01).
 */
class ClienteServiceTest {

    private ClienteRepository clienteRepository;
    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        clienteRepository = mock(ClienteRepository.class);
        TipoClienteRepository tipoClienteRepository = mock(TipoClienteRepository.class);
        AuditoriaClient auditoria = mock(AuditoriaClient.class);
        clienteService = new ClienteService(clienteRepository, tipoClienteRepository, auditoria);
    }

    private Cliente clienteActivo() {
        TipoCliente tipo = new TipoCliente();
        tipo.setId(1L);
        tipo.setNombre("Corporativo");

        Cliente c = new Cliente();
        c.setId(5L);
        c.setNombreRazonSocial("Grupo Financiero del Valle");
        c.setNit("1234567-8");
        c.setTipoCliente(tipo);
        c.setActivo(true);
        return c;
    }

    @Test
    @DisplayName("Eliminar un cliente solo cambia activo a falso y nunca lo borra")
    void eliminacionLogicaNoBorraFisicamente() {
        Cliente cliente = clienteActivo();
        when(clienteRepository.findById(5L)).thenReturn(Optional.of(cliente));

        clienteService.eliminarLogico(5L, 1L, "Omar Cabrera", "127.0.0.1");

        assertFalse(cliente.isActivo(), "El cliente debe quedar inactivo");
        verify(clienteRepository, never()).delete(any(Cliente.class));
        verify(clienteRepository, never()).deleteById(anyLong());
        verify(clienteRepository).save(cliente);
    }

    @Test
    @DisplayName("No se puede dar de baja dos veces al mismo cliente")
    void noPermiteBajaDuplicada() {
        Cliente cliente = clienteActivo();
        cliente.setActivo(false);
        when(clienteRepository.findById(5L)).thenReturn(Optional.of(cliente));

        assertThrows(ReglaNegocioException.class,
                () -> clienteService.eliminarLogico(5L, 1L, "Omar", "127.0.0.1"));
        verify(clienteRepository, never()).save(any());
    }
}
