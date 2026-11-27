package gt.edu.umg.skynet.clientes.dto;

import gt.edu.umg.skynet.clientes.domain.TipoCliente;

public record TipoClienteDto(Long id, String nombre, boolean activo) {
    public static TipoClienteDto from(TipoCliente t) {
        return new TipoClienteDto(t.getId(), t.getNombre(), t.isActivo());
    }
}
