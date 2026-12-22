package io.github.eduardomoraiis.motorlog.core.rules;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;

public class ValidadorAnoVeiculo {
    private ValidadorAnoVeiculo() {}

    public static void validarAno(int anoVeiculo, int anoAtual){
        if(anoVeiculo < 1900){
            throw new RegraNegocioException("O ano do veíxulo não pode ser inferior a 1900.");
        }

        if(anoVeiculo > (anoAtual + 1)){
            throw new RegraNegocioException("O ano do veículo não pode ser maior que " + (anoAtual + 1) + ".");
        }
    }
}
