package gt.edu.umg.skynet.seguridad.repo;

import gt.edu.umg.skynet.seguridad.domain.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    List<Rol> findAllByOrderByIdAsc();
    Optional<Rol> findByNombreIgnoreCase(String nombre);
}
