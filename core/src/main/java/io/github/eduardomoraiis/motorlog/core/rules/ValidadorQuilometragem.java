package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;

public class ValidadorQuilometragem {
    public static void validarQuilometragem(int quilometragemAtual, int quilometragemNova){
        if(quilometragemNova < 0){
            throw new RegraNegocioException("Quilometragem informada é negativa.");
        }

        if(quilometragemNova < quilometragemAtual){
            throw new RegraNegocioException("Quilometragem informada (" + quilometragemNova + ") e menor quilometragem atual (" + quilometragemAtual + ").");
        }
    }
}
