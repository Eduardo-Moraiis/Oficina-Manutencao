package io.github.eduardomoraiis.motorlog.api.persistence.entity;

import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import io.github.eduardomoraiis.motorlog.core.rules.ValidadorQuilometragem;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "veiculo")
public class VeiculoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Column(name = "placa", nullable = false, unique = true, length = 7)
    private String placa;

    @Column(name = "chassi", nullable = false, unique = true, length = 17)
    private String chassi;

    @Column(name = "marca", nullable = false, length = 50)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 80)
    private String modelo;

    @Column(name = "ano", nullable = false)
    private Integer ano;

    @Column(name = "km_atual", nullable = false)
    private Integer kmAtual;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected VeiculoEntity() {}

    public VeiculoEntity(ClienteEntity cliente, String placa, String chassi, String marca, String modelo, Integer ano, Integer kmAtual) {
        this.cliente = cliente;
        this.placa = placa;
        this.chassi = chassi;
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.kmAtual = kmAtual;
    }

    public UUID getId() {
        return id;
    }

    public ClienteEntity getCliente() {
        return cliente;
    }

    public String getPlaca() {
        return placa;
    }

    public String getChassi() {
        return chassi;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public Integer getAno() {
        return ano;
    }

    public Integer getKmAtual() {
        return kmAtual;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCliente(ClienteEntity cliente) {
        this.cliente = cliente;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public void atualizarKm(Integer kmNova) {
        ValidadorQuilometragem.validarQuilometragem(this.kmAtual, kmNova);
        this.kmAtual = kmNova;
    }
}

