package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.model.ItemOS;

import java.math.BigDecimal;
import java.util.List;

public class CalculadoraOS {

    private CalculadoraOS() {
    }

    public static BigDecimal total(List<ItemOS> itens) {
        return itens.stream()
                .map(ItemOS::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
