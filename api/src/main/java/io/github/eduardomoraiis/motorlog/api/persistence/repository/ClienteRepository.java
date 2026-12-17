package io.github.eduardomoraiis.motorlog.api.persistence.repository;

import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<ClienteEntity, UUID> {
    boolean existsByCpf(String cpf);

    Optional<ClienteEntity> findByCpf(String cpf);
}
