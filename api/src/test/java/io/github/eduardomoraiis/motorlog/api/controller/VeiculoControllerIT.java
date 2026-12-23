package io.github.eduardomoraiis.motorlog.api.controller;

import io.github.eduardomoraiis.motorlog.api.TestcontainersConfiguration;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.VeiculoEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.ClienteRepository;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de veículo.
 * Sobem a aplicação inteira com um PostgreSQL descartável (Testcontainers).
 * Cada teste roda numa transação desfeita ao final.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class VeiculoControllerIT {

    private static final String PLACA = "ABC1D23";
    private static final String CHASSI = "9BWZZZ377VT004251";
    private static final String OUTRA_PLACA = "XYZ9A87";
    private static final String OUTRO_CHASSI = "9BWZZZ377VT004252";
    private static final UUID ID_INEXISTENTE = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    // Todo veículo precisa de um dono: cada teste começa com um cliente salvo.
    private ClienteEntity cliente;

    @BeforeEach
    void criarCliente() {
        cliente = clienteRepository.save(new ClienteEntity("João Silva", "52998224725", "31999998888", null));
    }

    private static String json(UUID clienteId, String placa, String chassi, int ano, int km) {
        return """
                {
                  "clienteId": "%s",
                  "placa": "%s",
                  "chassi": "%s",
                  "marca": "Volkswagen",
                  "modelo": "Gol 1.6",
                  "ano": %d,
                  "kmAtual": %d
                }
                """.formatted(clienteId, placa, chassi, ano, km);
    }

    private String jsonValido() {
        return json(cliente.getId(), PLACA, CHASSI, 2020, 45000);
    }

    private VeiculoEntity veiculoSalvo() {
        return veiculoRepository.save(
                new VeiculoEntity(cliente, PLACA, CHASSI, "Volkswagen", "Gol 1.6", 2020, 45000));
    }

    private static String jsonKm(int km) {
        return """
                { "km": %d }
                """.formatted(km);
    }

    // ---------- POST /veiculos ----------

    @Test
    void cadastrarVeiculoValidoRetorna201() throws Exception {
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.clienteId").value(cliente.getId().toString()))
                .andExpect(jsonPath("$.placa").value(PLACA))
                .andExpect(jsonPath("$.kmAtual").value(45000))
                .andExpect(jsonPath("$.criadoEm").exists());
    }

    @Test
    void cadastrarComPlacaDuplicadaRetorna422() throws Exception {
        veiculoSalvo();

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(cliente.getId(), PLACA, OUTRO_CHASSI, 2020, 0)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Já existe um veículo com a placa " + PLACA + "."));
    }

    @Test
    void cadastrarComChassiDuplicadoRetorna422() throws Exception {
        veiculoSalvo();

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(cliente.getId(), OUTRA_PLACA, CHASSI, 2020, 0)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Já existe um veículo com o chassi " + CHASSI + "."));
    }

    @Test
    void cadastrarComClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(ID_INEXISTENTE, PLACA, CHASSI, 2020, 0)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Cliente não encontrado."));
    }

    @Test
    void cadastrarComAnoNoFuturoRetorna422() throws Exception {
        // Dois anos à frente: logo depois do limite permitido (ano atual + 1), em qualquer ano.
        int anoInvalido = Year.now().getValue() + 2;

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(cliente.getId(), PLACA, CHASSI, anoInvalido, 0)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cadastrarComModeloDoAnoSeguinteRetorna201() throws Exception {
        int anoSeguinte = Year.now().getValue() + 1;

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(cliente.getId(), PLACA, CHASSI, anoSeguinte, 0)))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarComPlacaInvalidaRetorna400ComOCampo() throws Exception {
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(cliente.getId(), "abc-1234", CHASSI, 2020, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.placa").exists());
    }

    // ---------- GET /veiculos ----------

    @Test
    void listarIncluiVeiculoCadastrado() throws Exception {
        veiculoSalvo();

        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].placa", hasItem(PLACA)));
    }

    // ---------- GET /veiculos/{id} ----------

    @Test
    void buscarPorIdExistenteRetorna200() throws Exception {
        VeiculoEntity veiculo = veiculoSalvo();

        mockMvc.perform(get("/veiculos/{id}", veiculo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(veiculo.getId().toString()))
                .andExpect(jsonPath("$.clienteId").value(cliente.getId().toString()));
    }

    @Test
    void buscarPorIdInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/veiculos/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Veículo não encontrado."));
    }

    // ---------- GET /clientes/{id}/veiculos ----------

    @Test
    void listarVeiculosDoClienteRetornaOVeiculo() throws Exception {
        VeiculoEntity veiculo = veiculoSalvo();

        mockMvc.perform(get("/clientes/{id}/veiculos", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(veiculo.getId().toString())));
    }

    @Test
    void listarVeiculosDeClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{id}/veiculos", ID_INEXISTENTE))
                .andExpect(status().isNotFound());
    }

    // ---------- PATCH /veiculos/{id}/km ----------

    @Test
    void atualizarKmParaValorMaiorRetorna200() throws Exception {
        VeiculoEntity veiculo = veiculoSalvo();

        mockMvc.perform(patch("/veiculos/{id}/km", veiculo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonKm(52000)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kmAtual").value(52000));
    }

    @Test
    void atualizarKmParaValorMenorRetorna422() throws Exception {
        VeiculoEntity veiculo = veiculoSalvo();

        mockMvc.perform(patch("/veiculos/{id}/km", veiculo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonKm(40000)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void atualizarKmNegativaRetorna400() throws Exception {
        VeiculoEntity veiculo = veiculoSalvo();

        mockMvc.perform(patch("/veiculos/{id}/km", veiculo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonKm(-1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.km").exists());
    }

    @Test
    void atualizarKmDeVeiculoInexistenteRetorna404() throws Exception {
        mockMvc.perform(patch("/veiculos/{id}/km", ID_INEXISTENTE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonKm(52000)))
                .andExpect(status().isNotFound());
    }
}
