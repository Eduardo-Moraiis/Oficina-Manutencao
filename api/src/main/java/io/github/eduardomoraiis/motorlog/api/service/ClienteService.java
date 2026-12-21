package io.github.eduardomoraiis.motorlog.api.service;

import io.github.eduardomoraiis.motorlog.api.dto.request.ClienteRequest;
import io.github.eduardomoraiis.motorlog.api.dto.response.ClienteResponse;
import io.github.eduardomoraiis.motorlog.api.exception.RecursoNaoEncontradoException;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.ClienteRepository;
import io.github.eduardomoraiis.motorlog.core.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteResponse cadastrar(ClienteRequest request) {
        if (clienteRepository.existsByCpf(request.cpf())) {
            throw new RegraNegocioException("O cliente de CPF " + request.cpf() + " já existe.");
        }

        ClienteEntity clienteEntity = new ClienteEntity(request.nome(), request.cpf(), request.telefone(), request.email());

        ClienteEntity salvo = clienteRepository.save(clienteEntity);

        return ClienteResponse.from(salvo);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(UUID id) {
        return ClienteResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(ClienteResponse::from)
                .toList();
    }

    @Transactional
    public ClienteResponse atualizar(UUID id, ClienteRequest request) {
        ClienteEntity cliente = buscarEntidade(id);

        if (!cliente.getCpf().equals(request.cpf())) {
            throw new RegraNegocioException("O CPF do cliente não pode ser alterado.");
        }

        cliente.setNome(request.nome());
        cliente.setTelefone(request.telefone());
        cliente.setEmail(request.email());

        // Sem save(): a entidade foi carregada nesta transação, então o
        // Hibernate grava as alterações sozinho ao final do método (dirty checking).
        return ClienteResponse.from(cliente);
    }

    private ClienteEntity buscarEntidade(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }
}
