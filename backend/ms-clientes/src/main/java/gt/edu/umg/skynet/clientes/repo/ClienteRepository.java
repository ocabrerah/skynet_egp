package gt.edu.umg.skynet.clientes.repo;

import gt.edu.umg.skynet.clientes.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long>, JpaSpecificationExecutor<Cliente> {

    boolean existsByNitIgnoreCase(String nit);

    boolean existsByNitIgnoreCaseAndIdNot(String nit, Long id);

    List<Cliente> findByActivoTrueOrderByNombreRazonSocialAsc();

    long countByActivoTrue();

    long countByTipoClienteIdAndActivoTrue(Long tipoClienteId);
}
