package gt.edu.umg.skynet.visitas.dto;

import java.math.BigDecimal;

/** Vista reducida del cliente que entrega ms-clientes. */
public record ClienteResumen(Long id, String nombre, String nit, String email, String telefono,
                             String direccion, BigDecimal latitud, BigDecimal longitud,
                             String departamento, String municipio, boolean activo) {
}
