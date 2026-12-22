package io.github.eduardomoraiis.motorlog.api.controller;

import io.github.eduardomoraiis.motorlog.api.dto.request.AtualizarKmRequest;
import io.github.eduardomoraiis.motorlog.api.dto.request.VeiculoRequest;
import io.github.eduardomoraiis.motorlog.api.dto.response.VeiculoResponse;
import io.github.eduardomoraiis.motorlog.api.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<VeiculoResponse> cadastrar(@Valid @RequestBody VeiculoRequest request) {
        VeiculoResponse criado = veiculoService.cadastrar(request);
        URI local = URI.create("/veiculos/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<VeiculoResponse>> listar() {
        List<VeiculoResponse> veiculos = veiculoService.listar();
        return ResponseEntity.ok(veiculos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeiculoResponse> buscarPorId(@PathVariable UUID id) {
        VeiculoResponse veiculo = veiculoService.buscarPorId(id);
        return ResponseEntity.ok(veiculo);
    }

    @PatchMapping("/{id}/km")
    public ResponseEntity<VeiculoResponse> atualizarKm(@PathVariable UUID id, @Valid @RequestBody AtualizarKmRequest request) {
        VeiculoResponse veiculo = veiculoService.atualizarKm(id, request.km());
        return ResponseEntity.ok(veiculo);
    }
}
