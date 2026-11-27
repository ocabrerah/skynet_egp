package gt.edu.umg.skynet.visitas.repo;

import gt.edu.umg.skynet.visitas.domain.TipoVisita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TipoVisitaRepository extends JpaRepository<TipoVisita, Long> {

    List<TipoVisita> findAllByOrderByNombreAsc();

    List<TipoVisita> findByActivoTrueOrderByNombreAsc();

    Optional<TipoVisita> findByNombreIgnoreCase(String nombre);
}
