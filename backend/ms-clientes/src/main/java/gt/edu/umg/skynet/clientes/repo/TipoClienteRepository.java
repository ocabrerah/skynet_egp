package gt.edu.umg.skynet.clientes.repo;

import gt.edu.umg.skynet.clientes.domain.TipoCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoClienteRepository extends JpaRepository<TipoCliente, Long> {
    List<TipoCliente> findAllByOrderByNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
