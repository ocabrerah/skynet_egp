package gt.edu.umg.skynet.seguridad.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IdsRequest(@NotNull List<Long> ids) {}
