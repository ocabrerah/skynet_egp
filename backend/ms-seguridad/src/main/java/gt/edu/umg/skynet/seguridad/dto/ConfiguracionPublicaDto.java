package gt.edu.umg.skynet.seguridad.dto;

public record ConfiguracionPublicaDto(
        String empresaNombre,
        String horarioInicio,
        String horarioFin,
        String googleMapsApiKey,
        String zonaHoraria
) {}
