package io.github.eduardomoraiis.motorlog.core.model;

import io.github.eduardomoraiis.motorlog.core.enums.TipoItem;
import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ItemOS(TipoItem tipoItem, String descricao, BigDecimal quantidade, BigDecimal valorUnitario) {

    public ItemOS {
        if (tipoItem == null) {
            throw new RegraNegocioException("O tipo do item é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new RegraNegocioException("A descrição do item é obrigatória.");
        }
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        if (valorUnitario == null || valorUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("O valor unitário não pode ser negativo.");
        }
    }

    public BigDecimal subtotal() {
        return quantidade.multiply(valorUnitario).setScale(2, RoundingMode.HALF_UP);
    }
}
