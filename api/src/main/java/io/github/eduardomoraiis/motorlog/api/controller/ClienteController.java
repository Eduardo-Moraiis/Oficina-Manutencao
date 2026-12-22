package io.github.eduardomoraiis.motorlog.api.controller;

import io.github.eduardomoraiis.motorlog.api.dto.request.ClienteRequest;
import io.github.eduardomoraiis.motorlog.api.dto.response.ClienteResponse;
import io.github.eduardomoraiis.motorlog.api.dto.response.VeiculoResponse;
import io.github.eduardomoraiis.motorlog.api.service.ClienteService;
import io.github.eduardomoraiis.motorlog.api.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final VeiculoService veiculoService;

    public ClienteController(ClienteService clienteService, VeiculoService veiculoService) {
        this.clienteService = clienteService;
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> cadastrar(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse criado = clienteService.cadastrar(request);
        URI local = URI.create("/clientes/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar() {
        List<ClienteResponse> clientes = clienteService.listar();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable UUID id) {
        ClienteResponse cliente = clienteService.buscarPorId(id);
        return ResponseEntity.ok(cliente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody ClienteRequest request) {
        ClienteResponse atualizado = clienteService.atualizar(id, request);
        return ResponseEntity.ok(atualizado);
    }

    @GetMapping("/{id}/veiculos")
    public ResponseEntity<List<VeiculoResponse>> listarVeiculos(@PathVariable UUID id) {
        List<VeiculoResponse> veiculos = veiculoService.listarPorCliente(id);
        return ResponseEntity.ok(veiculos);
    }
}
