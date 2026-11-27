package gt.edu.umg.skynet.visitas.repo;

import gt.edu.umg.skynet.visitas.domain.Evidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {

    List<Evidencia> findByVisitaIdOrderByFechaHoraAsc(Long visitaId);

    List<Evidencia> findByVisitaIdInOrderByFechaHoraAsc(Collection<Long> visitaIds);

    long countByVisitaId(Long visitaId);
}
