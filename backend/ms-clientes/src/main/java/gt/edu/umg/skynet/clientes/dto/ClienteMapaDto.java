package gt.edu.umg.skynet.clientes.dto;

import gt.edu.umg.skynet.clientes.domain.Cliente;

import java.math.BigDecimal;

public record ClienteMapaDto(Long id, String nombre, String direccion, String telefono,
                             BigDecimal latitud, BigDecimal longitud, String tipoCliente) {
    public static ClienteMapaDto from(Cliente c) {
        return new ClienteMapaDto(c.getId(), c.getNombreRazonSocial(), c.getDireccion(),
                c.getTelefono(), c.getLatitud(), c.getLongitud(), c.getTipoCliente().getNombre());
    }
}
