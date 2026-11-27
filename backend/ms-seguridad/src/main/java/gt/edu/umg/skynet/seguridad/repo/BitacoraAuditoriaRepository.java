package gt.edu.umg.skynet.seguridad.repo;

import gt.edu.umg.skynet.seguridad.domain.BitacoraAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BitacoraAuditoriaRepository extends JpaRepository<BitacoraAuditoria, Long>, JpaSpecificationExecutor<BitacoraAuditoria> {
}
