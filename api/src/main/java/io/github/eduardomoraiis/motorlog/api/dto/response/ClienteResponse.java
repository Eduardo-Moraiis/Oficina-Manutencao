package io.github.eduardomoraiis.motorlog.api.dto.response;

import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;

import java.time.Instant;
import java.util.UUID;

public record ClienteResponse(UUID id,
                              String nome,
                              String cpf,
                              String telefone,
                              String email,
                              Instant criadoEm) {
    public static ClienteResponse from(ClienteEntity entity) {
        return new ClienteResponse(
                entity.getId(),
                entity.getNome(),
                entity.getCpf(),
                entity.getTelefone(),
                entity.getEmail(),
                entity.getCriadoEm()
        );
    }
}
