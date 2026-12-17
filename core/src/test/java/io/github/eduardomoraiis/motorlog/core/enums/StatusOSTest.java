package io.github.eduardomoraiis.motorlog.core.enums;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class StatusOSTest {

    @Test
    void orcamentoPodeSerAprovado() {
        StatusOS atual = StatusOS.ORCAMENTO;

        boolean resultado = atual.podeIrPara(StatusOS.APROVADA);

        assertTrue(resultado);
    }

    @Test
    void orcamentoNaoPodeIrDiretoParaExecucao() {
        StatusOS atual = StatusOS.ORCAMENTO;

        boolean resultado = atual.podeIrPara(StatusOS.EM_EXECUCAO);

        assertFalse(resultado);
    }

    @Test
    void osConcluidaNaoVoltaParaExecucao() {
        StatusOS atual = StatusOS.CONCLUIDA;

        boolean resultado = atual.podeIrPara(StatusOS.EM_EXECUCAO);

        assertFalse(resultado);
    }

    @ParameterizedTest(name = "{0} -> {1} deve ser {2}")
    @CsvSource({
            "ORCAMENTO,   APROVADA,    true",
            "ORCAMENTO,   CANCELADA,   true",
            "ORCAMENTO,   EM_EXECUCAO, false",
            "ORCAMENTO,   CONCLUIDA,   false",
            "ORCAMENTO,   ORCAMENTO,   false",
            "APROVADA,    EM_EXECUCAO, true",
            "APROVADA,    CANCELADA,   true",
            "APROVADA,    ORCAMENTO,   false",
            "APROVADA,    CONCLUIDA,   false",
            "EM_EXECUCAO, CONCLUIDA,   true",
            "EM_EXECUCAO, CANCELADA,   false",
            "EM_EXECUCAO, APROVADA,    false",
            "CONCLUIDA,   ORCAMENTO,   false",
            "CONCLUIDA,   CANCELADA,   false",
            "CANCELADA,   ORCAMENTO,   false",
            "CANCELADA,   APROVADA,    false"
    })
    void verificaTabelaDeTransicoes(StatusOS origem, StatusOS destino, boolean esperado) {
        assertEquals(esperado, origem.podeIrPara(destino));
    }

    @ParameterizedTest
    @EnumSource(value = StatusOS.class, names = {"CONCLUIDA", "CANCELADA"})
    void statusFinaisSaoFinais(StatusOS status) {
        assertTrue(status.isFinal());
    }

    @ParameterizedTest
    @EnumSource(value = StatusOS.class, names = {"CONCLUIDA", "CANCELADA"}, mode = EnumSource.Mode.EXCLUDE)
    void statusIntermediariosNaoSaoFinais(StatusOS status) {
        assertFalse(status.isFinal());
    }

    @Test
    void transicaoInvalidaLancaExcecao() {
        StatusOS status = StatusOS.CONCLUIDA;

        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> status.validarTransicao(StatusOS.ORCAMENTO));

        assertEquals("Transição inválida: CONCLUIDA -> ORCAMENTO", excecao.getMessage());
    }

    @Test
    void transicaoValidaNaoLancaExcecao() {
        StatusOS status = StatusOS.ORCAMENTO;

        assertDoesNotThrow(() -> status.validarTransicao(StatusOS.APROVADA));
    }
}
