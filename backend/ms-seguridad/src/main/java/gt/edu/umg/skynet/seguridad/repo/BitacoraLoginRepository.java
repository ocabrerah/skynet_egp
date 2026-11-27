package gt.edu.umg.skynet.seguridad.repo;

import gt.edu.umg.skynet.seguridad.domain.BitacoraLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BitacoraLoginRepository extends JpaRepository<BitacoraLogin, Long>, JpaSpecificationExecutor<BitacoraLogin> {
}
