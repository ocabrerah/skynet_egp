package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.BitacoraAuditoria;
import gt.edu.umg.skynet.seguridad.domain.BitacoraLogin;
import gt.edu.umg.skynet.seguridad.dto.AuditoriaDto;
import gt.edu.umg.skynet.seguridad.dto.LoginBitacoraDto;
import gt.edu.umg.skynet.seguridad.repo.BitacoraAuditoriaRepository;
import gt.edu.umg.skynet.seguridad.repo.BitacoraLoginRepository;
import gt.edu.umg.skynet.seguridad.web.PageResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuditoriaService {

    private final BitacoraAuditoriaRepository auditoriaRepository;
    private final BitacoraLoginRepository loginRepository;

    public AuditoriaService(BitacoraAuditoriaRepository auditoriaRepository,
                            BitacoraLoginRepository loginRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.loginRepository = loginRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditoriaDto> listar(Long usuarioId, String accion, String entidad, String texto,
                                             LocalDate desde, LocalDate hasta, int pagina, int tamano) {
        Specification<BitacoraAuditoria> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (usuarioId != null) {
                filtros.add(cb.equal(root.get("usuarioId"), usuarioId));
            }
            if (accion != null && !accion.isBlank()) {
                filtros.add(cb.equal(cb.upper(root.get("accion")), accion.trim().toUpperCase()));
            }
            if (entidad != null && !entidad.isBlank()) {
                filtros.add(cb.equal(cb.upper(root.get("entidad")), entidad.trim().toUpperCase()));
            }
            if (texto != null && !texto.isBlank()) {
                String like = "%" + texto.trim().toLowerCase() + "%";
                filtros.add(cb.or(
                        cb.like(cb.lower(root.get("detalle")), like),
                        cb.like(cb.lower(root.get("usuarioNombre")), like)));
            }
            if (desde != null) {
                filtros.add(cb.greaterThanOrEqualTo(root.get("fechaHora"), desde.atStartOfDay()));
            }
            if (hasta != null) {
                filtros.add(cb.lessThan(root.get("fechaHora"), hasta.plusDays(1).atStartOfDay()));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        Page<BitacoraAuditoria> page = auditoriaRepository.findAll(spec,
                PageRequest.of(Math.max(pagina, 0), tamano(tamano), Sort.by(Sort.Direction.DESC, "fechaHora")));
        return PageResponse.de(page, AuditoriaDto::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<LoginBitacoraDto> listarLogins(String username, Boolean exitoso,
                                                       LocalDate desde, LocalDate hasta,
                                                       int pagina, int tamano) {
        Specification<BitacoraLogin> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (username != null && !username.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("username")),
                        "%" + username.trim().toLowerCase() + "%"));
            }
            if (exitoso != null) {
                filtros.add(cb.equal(root.get("exitoso"), exitoso));
            }
            if (desde != null) {
                filtros.add(cb.greaterThanOrEqualTo(root.get("fechaHora"), desde.atStartOfDay()));
            }
            if (hasta != null) {
                filtros.add(cb.lessThan(root.get("fechaHora"), hasta.plusDays(1).atStartOfDay()));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        Page<BitacoraLogin> page = loginRepository.findAll(spec,
                PageRequest.of(Math.max(pagina, 0), tamano(tamano), Sort.by(Sort.Direction.DESC, "fechaHora")));
        return PageResponse.de(page, LoginBitacoraDto::from);
    }

    private int tamano(int tamano) {
        if (tamano <= 0) return 20;
        return Math.min(tamano, 200);
    }

    static LocalDateTime inicioDelDia(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay();
    }
}
