package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.enums.TipoItem;
import io.github.eduardomoraiis.motorlog.core.model.ItemOS;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraOSTest {

    // Compara pelo valor, ignorando a escala (0 e 0.00 são iguais aqui)
    private static void assertValor(String esperado, BigDecimal atual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(atual),
                () -> "esperado " + esperado + ", mas foi " + atual);
    }

    @Test
    void listaVaziaTotalZero() {
        assertValor("0", CalculadoraOS.total(List.of()));
    }

    @Test
    void umItemTotalIgualAoSubtotal() {
        ItemOS filtro = new ItemOS(TipoItem.PECA, "Filtro de óleo", BigDecimal.ONE, new BigDecimal("45.90"));

        assertValor("45.90", CalculadoraOS.total(List.of(filtro)));
    }

    @Test
    void variosItensSomaPecasEMaoDeObra() {
        List<ItemOS> itens = List.of(
                new ItemOS(TipoItem.PECA, "Óleo 5W30", new BigDecimal("4"), new BigDecimal("39.90")),       // 159.60
                new ItemOS(TipoItem.PECA, "Filtro de óleo", BigDecimal.ONE, new BigDecimal("45.90")),       //  45.90
                new ItemOS(TipoItem.MAO_DE_OBRA, "Troca de óleo", new BigDecimal("0.5"), new BigDecimal("120.00")) // 60.00
        );

        assertValor("265.50", CalculadoraOS.total(itens));
    }
}
