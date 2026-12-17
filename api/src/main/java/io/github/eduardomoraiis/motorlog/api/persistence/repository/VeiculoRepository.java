package io.github.eduardomoraiis.motorlog.api.persistence.repository;

import io.github.eduardomoraiis.motorlog.api.persistence.entity.VeiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VeiculoRepository extends JpaRepository<VeiculoEntity, UUID> {
    boolean existsByPlaca(String placa);
    boolean existsByChassi(String chassi);
    List<VeiculoEntity> findByClienteId(UUID clienteId);

}
