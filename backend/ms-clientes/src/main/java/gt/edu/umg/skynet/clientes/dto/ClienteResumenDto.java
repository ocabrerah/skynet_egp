package gt.edu.umg.skynet.clientes.dto;

import gt.edu.umg.skynet.clientes.domain.Cliente;

import java.math.BigDecimal;

public record ClienteResumenDto(Long id, String nombre, String nit, String email, String telefono,
                                String direccion, BigDecimal latitud, BigDecimal longitud,
                                String departamento, String municipio, boolean activo) {

    public static ClienteResumenDto from(Cliente c) {
        return new ClienteResumenDto(c.getId(), c.getNombreRazonSocial(), c.getNit(), c.getEmail(),
                c.getTelefono(), c.getDireccion(), c.getLatitud(), c.getLongitud(),
                c.getDepartamento(), c.getMunicipio(), c.isActivo());
    }
}
