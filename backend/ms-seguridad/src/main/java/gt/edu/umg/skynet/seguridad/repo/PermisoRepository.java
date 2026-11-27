package gt.edu.umg.skynet.seguridad.repo;

import gt.edu.umg.skynet.seguridad.domain.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
    List<Permiso> findAllByOrderByCodigoAsc();
}
