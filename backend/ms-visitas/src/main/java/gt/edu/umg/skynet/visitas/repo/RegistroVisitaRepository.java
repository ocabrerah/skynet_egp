package gt.edu.umg.skynet.visitas.repo;

import gt.edu.umg.skynet.visitas.domain.RegistroVisita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RegistroVisitaRepository extends JpaRepository<RegistroVisita, Long> {

    Optional<RegistroVisita> findByVisitaId(Long visitaId);

    List<RegistroVisita> findByVisitaIdIn(Collection<Long> visitaIds);
}
