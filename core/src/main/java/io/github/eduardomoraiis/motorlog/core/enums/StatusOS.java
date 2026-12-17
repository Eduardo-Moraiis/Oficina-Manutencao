package io.github.eduardomoraiis.motorlog.core.enums;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;

public enum StatusOS {
    ORCAMENTO, APROVADA, EM_EXECUCAO, CONCLUIDA, CANCELADA;

    public boolean podeIrPara(StatusOS destino) {
        return switch (this) {
            case ORCAMENTO -> destino == APROVADA || destino == CANCELADA;
            case APROVADA -> destino == EM_EXECUCAO || destino == CANCELADA;
            case EM_EXECUCAO -> destino == CONCLUIDA;
            case CONCLUIDA, CANCELADA -> false;
        };
    }

    public boolean isFinal(){
        return this == CANCELADA || this == CONCLUIDA;
    }

    public void validarTransicao(StatusOS destino){
        if(!podeIrPara(destino)){
            throw new RegraNegocioException("Transição inválida: " + this + " -> " + destino);
        }
    }
}


