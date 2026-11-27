package gt.edu.umg.skynet.clientes.dto;

import gt.edu.umg.skynet.clientes.domain.Cliente;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ClienteDto(Long id, String nombreRazonSocial, String nit, String direccion, String telefono,
                         String email, BigDecimal latitud, BigDecimal longitud, Long tipoClienteId,
                         String tipoCliente, String departamento, String municipio, boolean activo,
                         LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {

    public static ClienteDto from(Cliente c) {
        return new ClienteDto(c.getId(), c.getNombreRazonSocial(), c.getNit(), c.getDireccion(),
                c.getTelefono(), c.getEmail(), c.getLatitud(), c.getLongitud(),
                c.getTipoCliente().getId(), c.getTipoCliente().getNombre(), c.getDepartamento(),
                c.getMunicipio(), c.isActivo(), c.getFechaCreacion(), c.getFechaActualizacion());
    }
}
