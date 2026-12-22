package io.github.eduardomoraiis.motorlog.api.service;

import io.github.eduardomoraiis.motorlog.api.dto.request.VeiculoRequest;
import io.github.eduardomoraiis.motorlog.api.dto.response.VeiculoResponse;
import io.github.eduardomoraiis.motorlog.api.exception.RecursoNaoEncontradoException;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.VeiculoEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.ClienteRepository;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.VeiculoRepository;
import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import io.github.eduardomoraiis.motorlog.core.rules.ValidadorAnoVeiculo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;

    public VeiculoService(VeiculoRepository veiculoRepository, ClienteRepository clienteRepository) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public VeiculoResponse cadastrar(VeiculoRequest request) {
        ValidadorAnoVeiculo.validarAno(request.ano(), Year.now().getValue());

        if (veiculoRepository.existsByPlaca(request.placa())) {
            throw new RegraNegocioException("Já existe um veículo com a placa " + request.placa() + ".");
        }

        if (veiculoRepository.existsByChassi(request.chassi())) {
            throw new RegraNegocioException("Já existe um veículo com o chassi " + request.chassi() + ".");
        }

        ClienteEntity cliente = buscarCliente(request.clienteId());

        VeiculoEntity veiculo = new VeiculoEntity(
                cliente,
                request.placa(),
                request.chassi(),
                request.marca(),
                request.modelo(),
                request.ano(),
                request.kmAtual());

        VeiculoEntity salvo = veiculoRepository.save(veiculo);

        return VeiculoResponse.from(salvo);
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(UUID id) {
        return VeiculoResponse.from(buscarVeiculo(id));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar() {
        return veiculoRepository.findAll()
                .stream()
                .map(VeiculoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listarPorCliente(UUID clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente não encontrado.");
        }

        return veiculoRepository.findByClienteId(clienteId)
                .stream()
                .map(VeiculoResponse::from)
                .toList();
    }

    @Transactional
    public VeiculoResponse atualizarKm(UUID id, int novaKm) {
        VeiculoEntity veiculo = buscarVeiculo(id);
        veiculo.atualizarKm(novaKm);

        // Sem save(): dirty checking grava a alteração ao final da transação.
        return VeiculoResponse.from(veiculo);
    }

    private ClienteEntity buscarCliente(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }

    private VeiculoEntity buscarVeiculo(UUID id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado."));
    }
}
