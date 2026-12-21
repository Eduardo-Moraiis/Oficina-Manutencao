package io.github.eduardomoraiis.motorlog.api.dto.response;

import io.github.eduardomoraiis.motorlog.api.persistence.entity.VeiculoEntity;

import java.time.Instant;
import java.util.UUID;

public record VeiculoResponse(
        UUID id,
        UUID clienteId,
        String placa,
        String chassi,
        String marca,
        String modelo,
        Integer ano,
        Integer kmAtual,
        Instant criadoEm
) {

    public static VeiculoResponse from(VeiculoEntity entity) {
        return new VeiculoResponse(
                entity.getId(),
                entity.getCliente().getId(),
                entity.getPlaca(),
                entity.getChassi(),
                entity.getMarca(),
                entity.getModelo(),
                entity.getAno(),
                entity.getKmAtual(),
                entity.getCriadoEm()
        );
    }
}
