package io.github.eduardomoraiis.motorlog.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record VeiculoRequest(
        @NotNull(message = "O cliente é obrigatório.")
        UUID clienteId,

        @NotBlank(message = "A placa é obrigatória.")
        @Pattern(regexp = "[A-Z]{3}[0-9][A-Z0-9][0-9]{2}",
                message = "A placa deve estar no padrão ABC1234 ou Mercosul ABC1D23, em letras maiúsculas e sem traço.")
        String placa,

        @NotBlank(message = "O chassi é obrigatório.")
        @Pattern(regexp = "[A-HJ-NPR-Z0-9]{17}",
                message = "O chassi deve ter 17 caracteres, em letras maiúsculas e números, sem as letras I, O e Q.")
        String chassi,

        @NotBlank(message = "A marca é obrigatória.")
        @Size(max = 50, message = "A marca deve ter no máximo 50 caracteres.")
        String marca,

        @NotBlank(message = "O modelo é obrigatório.")
        @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres.")
        String modelo,

        @NotNull(message = "O ano é obrigatório.")
        @Min(value = 1900, message = "O ano deve ser a partir de 1900.")
        Integer ano,

        @NotNull(message = "A quilometragem é obrigatória.")
        @PositiveOrZero(message = "A quilometragem não pode ser negativa.")
        Integer kmAtual
) {
}
