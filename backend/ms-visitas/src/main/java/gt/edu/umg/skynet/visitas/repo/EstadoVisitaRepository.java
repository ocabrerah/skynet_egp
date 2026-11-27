package gt.edu.umg.skynet.visitas.repo;

import gt.edu.umg.skynet.visitas.domain.EstadoVisita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstadoVisitaRepository extends JpaRepository<EstadoVisita, Long> {

    List<EstadoVisita> findAllByOrderByIdAsc();
}
