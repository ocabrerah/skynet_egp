package gt.edu.umg.skynet.seguridad.repo;

import gt.edu.umg.skynet.seguridad.domain.ParametroSistema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParametroSistemaRepository extends JpaRepository<ParametroSistema, Long> {
    Optional<ParametroSistema> findByClave(String clave);
}
