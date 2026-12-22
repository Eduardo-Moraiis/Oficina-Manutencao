package io.github.eduardomoraiis.motorlog.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AtualizarKmRequest(
        @NotNull(message = "A quilometragem é obrigatória.")
        @PositiveOrZero(message = "A quilometragem não pode ser negativa.")
        Integer km
) {
}
