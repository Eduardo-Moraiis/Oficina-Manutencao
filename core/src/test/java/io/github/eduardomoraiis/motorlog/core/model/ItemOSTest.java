package io.github.eduardomoraiis.motorlog.core.model;

import io.github.eduardomoraiis.motorlog.core.enums.TipoItem;
import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemOSTest {

    private static final BigDecimal UM = BigDecimal.ONE;
    private static final BigDecimal CEM = new BigDecimal("100.00");

    @Test
    void itemValidoEhCriado() {
        ItemOS item = new ItemOS(TipoItem.PECA, "Filtro de óleo", UM, new BigDecimal("45.90"));

        assertEquals(TipoItem.PECA, item.tipoItem());
        assertEquals("Filtro de óleo", item.descricao());
    }

    @Test
    void valorUnitarioZeroEhAceito() {
        assertDoesNotThrow(() -> new ItemOS(TipoItem.MAO_DE_OBRA, "Revisão cortesia", UM, BigDecimal.ZERO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.5"})
    void quantidadeZeroOuNegativaLancaExcecao(String quantidade) {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, "Filtro", new BigDecimal(quantidade), CEM));
    }

    @Test
    void valorUnitarioNegativoLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, "Filtro", UM, new BigDecimal("-0.01")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void descricaoEmBrancoLancaExcecao(String descricao) {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, descricao, UM, CEM));
    }

    @Test
    void tipoNuloLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(null, "Filtro", UM, CEM));
    }

    @Test
    void descricaoNulaLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, null, UM, CEM));
    }

    @Test
    void quantidadeNulaLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, "Filtro", null, CEM));
    }

    @Test
    void valorUnitarioNuloLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> new ItemOS(TipoItem.PECA, "Filtro", UM, null));
    }

    @Test
    void subtotalMultiplicaQuantidadePorValor() {
        ItemOS item = new ItemOS(TipoItem.MAO_DE_OBRA, "Troca de pastilhas", new BigDecimal("1.5"), new BigDecimal("80.00"));

        assertEquals(new BigDecimal("120.00"), item.subtotal());
    }

    @Test
    void subtotalArredondaParaCentavos() {
        // 1.5 x 33.33 = 49.995 -> arredonda para 50.00 (HALF_UP)
        ItemOS item = new ItemOS(TipoItem.MAO_DE_OBRA, "Diagnóstico", new BigDecimal("1.5"), new BigDecimal("33.33"));

        assertEquals(new BigDecimal("50.00"), item.subtotal());
    }
}
