package gt.edu.umg.skynet.clientes.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IdsRequest(@NotNull List<Long> ids) {}
