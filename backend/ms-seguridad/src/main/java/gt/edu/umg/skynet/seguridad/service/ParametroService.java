package gt.edu.umg.skynet.seguridad.service;

import gt.edu.umg.skynet.seguridad.domain.ParametroSistema;
import gt.edu.umg.skynet.seguridad.dto.ConfiguracionPublicaDto;
import gt.edu.umg.skynet.seguridad.dto.ParametroDto;
import gt.edu.umg.skynet.seguridad.error.RecursoNoEncontradoException;
import gt.edu.umg.skynet.seguridad.repo.ParametroSistemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParametroService {

    private final ParametroSistemaRepository repository;
    private final BitacoraService bitacoraService;

    public ParametroService(ParametroSistemaRepository repository, BitacoraService bitacoraService) {
        this.repository = repository;
        this.bitacoraService = bitacoraService;
    }

    @Transactional(readOnly = true)
    public List<ParametroDto> listar() {
        return repository.findAll().stream()
                .sorted((a, b) -> a.getClave().compareToIgnoreCase(b.getClave()))
                .map(ParametroDto::from).toList();
    }

    @Transactional(readOnly = true)
    public String valor(String clave, String porDefecto) {
        return repository.findByClave(clave).map(ParametroSistema::getValor).orElse(porDefecto);
    }

    @Transactional
    public ParametroDto actualizar(String clave, String valor, Long actorId, String actorNombre, String ip) {
        ParametroSistema parametro = repository.findByClave(clave)
                .orElseThrow(() -> new RecursoNoEncontradoException("Parametro no encontrado: " + clave));
        parametro.setValor(valor);
        parametro.setActualizadoEn(LocalDateTime.now());
        repository.save(parametro);
        bitacoraService.registrarAuditoria(actorId, actorNombre, "EDITAR", "PARAMETRO", parametro.getId(),
                "Parametro actualizado: " + clave, ip);
        return ParametroDto.from(parametro);
    }

    @Transactional(readOnly = true)
    public ConfiguracionPublicaDto publica() {
        return new ConfiguracionPublicaDto(
                valor("empresa_nombre", "SkyNet S.A."),
                valor("horario_inicio", "08:00"),
                valor("horario_fin", "17:00"),
                valor("google_maps_api_key", ""),
                valor("zona_horaria", "America/Guatemala"));
    }
}
