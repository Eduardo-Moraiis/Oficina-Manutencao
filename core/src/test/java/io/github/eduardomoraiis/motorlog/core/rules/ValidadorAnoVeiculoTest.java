package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorAnoVeiculoTest {

    // Ano "atual" fixo: os testes não mudam de resultado com a passagem do tempo.
    private static final int ANO_ATUAL = 2026;

    @Test
    void anoAtualEhAceito() {
        assertDoesNotThrow(() -> ValidadorAnoVeiculo.validarAno(2026, ANO_ATUAL));
    }

    @Test
    void modeloDoAnoSeguinteEhAceito() {
        assertDoesNotThrow(() -> ValidadorAnoVeiculo.validarAno(2027, ANO_ATUAL));
    }

    @Test
    void doisAnosNoFuturoLancaExcecao() {
        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> ValidadorAnoVeiculo.validarAno(2028, ANO_ATUAL));

        assertTrue(excecao.getMessage().contains("2027"),
                "a mensagem deve informar o ano máximo permitido (2027), mas foi: " + excecao.getMessage());
    }

    @Test
    void anoMinimoEhAceito() {
        assertDoesNotThrow(() -> ValidadorAnoVeiculo.validarAno(1900, ANO_ATUAL));
    }

    @Test
    void anoAnteriorA1900LancaExcecao() {
        assertThrows(RegraNegocioException.class,
                () -> ValidadorAnoVeiculo.validarAno(1899, ANO_ATUAL));
    }

    @ParameterizedTest(name = "ano {0} (atual {1}) -> aceito? {2}")
    @CsvSource({
            "1899, 2026, false",
            "1900, 2026, true",
            "2026, 2026, true",
            "2027, 2026, true",
            "2028, 2026, false",
            "2028, 2027, true"
    })
    void verificaFronteiras(int ano, int anoAtual, boolean aceito) {
        if (aceito) {
            assertDoesNotThrow(() -> ValidadorAnoVeiculo.validarAno(ano, anoAtual));
        } else {
            assertThrows(RegraNegocioException.class,
                    () -> ValidadorAnoVeiculo.validarAno(ano, anoAtual));
        }
    }
}
