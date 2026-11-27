package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.BitacoraAuditoria;
import gt.edu.umg.skynet.seguridad.domain.BitacoraLogin;
import gt.edu.umg.skynet.seguridad.dto.AuditoriaRequest;
import gt.edu.umg.skynet.seguridad.repo.BitacoraAuditoriaRepository;
import gt.edu.umg.skynet.seguridad.repo.BitacoraLoginRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Registro de bitacoras en transacciones independientes: una auditoria debe
 * persistirse aunque la operacion principal falle o se revierta (RF-03, RF-15, RN-07).
 */
@Service
public class BitacoraService {

    private final BitacoraLoginRepository loginRepository;
    private final BitacoraAuditoriaRepository auditoriaRepository;

    public BitacoraService(BitacoraLoginRepository loginRepository,
                           BitacoraAuditoriaRepository auditoriaRepository) {
        this.loginRepository = loginRepository;
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarLogin(Long usuarioId, String username, String rol, String ip,
                               boolean exitoso, String detalle) {
        BitacoraLogin registro = new BitacoraLogin();
        registro.setUsuarioId(usuarioId);
        registro.setUsername(username == null ? "desconocido" : username);
        registro.setRol(rol);
        registro.setIp(ip);
        registro.setFechaHora(LocalDateTime.now());
        registro.setExitoso(exitoso);
        registro.setDetalle(detalle);
        loginRepository.save(registro);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoria(Long usuarioId, String usuarioNombre, String accion,
                                   String entidad, Long entidadId, String detalle, String ip) {
        BitacoraAuditoria registro = new BitacoraAuditoria();
        registro.setUsuarioId(usuarioId);
        registro.setUsuarioNombre(usuarioNombre);
        registro.setAccion(accion);
        registro.setEntidad(entidad);
        registro.setEntidadId(entidadId);
        registro.setDetalle(detalle);
        registro.setFechaHora(LocalDateTime.now());
        registro.setIp(ip);
        auditoriaRepository.save(registro);
    }

    public void registrarAuditoria(AuditoriaRequest req) {
        registrarAuditoria(req.usuarioId(), req.usuarioNombre(), req.accion(), req.entidad(),
                req.entidadId(), req.detalle(), req.ip());
    }
}
