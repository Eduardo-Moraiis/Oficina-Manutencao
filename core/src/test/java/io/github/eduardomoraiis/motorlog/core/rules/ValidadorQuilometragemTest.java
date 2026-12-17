package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorQuilometragemTest {

    @Test
    void kmMaiorQueAtualEhAceita() {
        assertDoesNotThrow(() -> ValidadorQuilometragem.validarQuilometragem(52000, 52001));
    }

    @Test
    void kmIgualAAtualEhAceita() {
        assertDoesNotThrow(() -> ValidadorQuilometragem.validarQuilometragem(52000, 52000));
    }

    @Test
    void carroNovoComKmZeroEhAceito() {
        assertDoesNotThrow(() -> ValidadorQuilometragem.validarQuilometragem(0, 0));
    }

    @Test
    void kmMenorQueAtualLancaExcecao() {
        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> ValidadorQuilometragem.validarQuilometragem(52000, 51999));

        assertTrue(excecao.getMessage().contains("51999"),
                "a mensagem deve informar a km digitada");
        assertTrue(excecao.getMessage().contains("52000"),
                "a mensagem deve informar a km atual");
    }

    @Test
    void kmNegativaLancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> ValidadorQuilometragem.validarQuilometragem(0, -1));
    }

    @ParameterizedTest(name = "atual {0}, nova {1} -> aceita? {2}")
    @CsvSource({
            "1000,  999, false",
            "1000, 1000, true",
            "1000, 1001, true",
            "   0,   -1, false",
            "   0,    0, true"
    })
    void verificaFronteiras(int kmAtual, int kmNova, boolean aceita) {
        if (aceita) {
            assertDoesNotThrow(() -> ValidadorQuilometragem.validarQuilometragem(kmAtual, kmNova));
        } else {
            assertThrows(RegraNegocioException.class,
                    () -> ValidadorQuilometragem.validarQuilometragem(kmAtual, kmNova));
        }
    }
}
