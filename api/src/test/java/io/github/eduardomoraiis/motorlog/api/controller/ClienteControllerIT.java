package io.github.eduardomoraiis.motorlog.api.controller;

import io.github.eduardomoraiis.motorlog.api.TestcontainersConfiguration;
import io.github.eduardomoraiis.motorlog.api.persistence.entity.ClienteEntity;
import io.github.eduardomoraiis.motorlog.api.persistence.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de cliente.
 * Sobem a aplicação inteira com um PostgreSQL descartável (Testcontainers).
 * Cada teste roda numa transação desfeita ao final, então um não enxerga os dados do outro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ClienteControllerIT {

    // CPFs de teste válidos (dígitos verificadores corretos), não pertencem a pessoas reais.
    private static final String CPF_VALIDO = "52998224725";
    private static final String OUTRO_CPF_VALIDO = "11144477735";
    private static final String ID_INEXISTENTE = "00000000-0000-0000-0000-000000000000";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    private static String json(String nome, String cpf, String telefone) {
        return """
                {
                  "nome": "%s",
                  "cpf": "%s",
                  "telefone": "%s"
                }
                """.formatted(nome, cpf, telefone);
    }

    private ClienteEntity clienteSalvo() {
        return clienteRepository.save(new ClienteEntity("João Silva", CPF_VALIDO, "31999998888", null));
    }

    // ---------- POST /clientes ----------

    @Test
    void cadastrarClienteValidoRetorna201() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("João Silva", CPF_VALIDO, "31999998888")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.cpf").value(CPF_VALIDO))
                .andExpect(jsonPath("$.criadoEm").exists());
    }

    @Test
    void cadastrarComCpfInvalidoRetorna400ComOCampo() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("João Silva", "12345678900", "31999998888")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.cpf").exists());
    }

    @Test
    void cadastrarComNomeVazioRetorna400ComOCampo() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("", CPF_VALIDO, "31999998888")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("O nome é obrigatório."));
    }

    @Test
    void cadastrarComCpfDuplicadoRetorna422() throws Exception {
        clienteSalvo();

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Maria Souza", CPF_VALIDO, "31988887777")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    // ---------- GET /clientes ----------

    @Test
    void listarIncluiClienteCadastrado() throws Exception {
        clienteSalvo();

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].cpf", hasItem(CPF_VALIDO)));
    }

    // ---------- GET /clientes/{id} ----------

    @Test
    void buscarPorIdExistenteRetorna200() throws Exception {
        ClienteEntity cliente = clienteSalvo();

        mockMvc.perform(get("/clientes/{id}", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cliente.getId().toString()))
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    void buscarPorIdInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{id}", ID_INEXISTENTE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Cliente não encontrado."));
    }

    // ---------- PUT /clientes/{id} ----------

    @Test
    void atualizarTelefoneRetorna200ComODadoNovo() throws Exception {
        ClienteEntity cliente = clienteSalvo();

        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("João Silva", CPF_VALIDO, "31977776666")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefone").value("31977776666"));
    }

    @Test
    void atualizarTentandoMudarCpfRetorna422() throws Exception {
        ClienteEntity cliente = clienteSalvo();

        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("João Silva", OUTRO_CPF_VALIDO, "31999998888")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("O CPF do cliente não pode ser alterado."));
    }

    @Test
    void atualizarClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(put("/clientes/{id}", ID_INEXISTENTE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("João Silva", CPF_VALIDO, "31999998888")))
                .andExpect(status().isNotFound());
    }
}
