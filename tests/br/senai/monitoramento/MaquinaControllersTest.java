package br.senai.monitoramento;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.dados-dir=target/dados-teste")
@AutoConfigureMockMvc
class MaquinaControllersTest {

    private static final String MAQUINA = """
            {"nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em operação"}
            """;

    @Autowired
    private MockMvc mockMvc;

    // a) página inicial responde corretamente
    @Test
    void paginaInicialRespondeComBoasVindas() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    // b) /status retorna aplicação online
    @Test
    void statusRetornaAplicacaoOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    // c) é possível cadastrar uma máquina com nome, tipo, setor e status
    @Test
    void cadastraMaquina() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro").contentType(MediaType.APPLICATION_JSON).content(MAQUINA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Máquina CNC 01"))
                .andExpect(jsonPath("$.tipo").value("CNC"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    void cadastroSemCamposObrigatoriosRetorna400() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro").contentType(MediaType.APPLICATION_JSON).content("{\"nome\": \"X\"}"))
                .andExpect(status().isBadRequest());
    }

    // d) é possível listar as máquinas cadastradas
    @Test
    void listaMaquinasCadastradas() throws Exception {
        long id = cadastrarMaquina();
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
    }

    // e) é possível registrar dados de produção (consumo, horário e peças)
    @Test
    void registraProducao() throws Exception {
        long id = cadastrarMaquina();
        String producao = """
                {"maquinaId": %d, "consumoKw": 12.5, "horarioAcionamento": "08:30", "pecasProduzidas": 150}
                """.formatted(id);

        mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(producao))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maquinaId").value(id))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150));

        mockMvc.perform(get("/producao").param("maquinaId", String.valueOf(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].consumoKw").value(12.5))
                .andExpect(jsonPath("$[0].horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$[0].pecasProduzidas").value(150));
    }

    @Test
    void producaoDeMaquinaInexistenteRetorna400() throws Exception {
        String producao = """
                {"maquinaId": 999999, "consumoKw": 1.0, "horarioAcionamento": "08:30", "pecasProduzidas": 1}
                """;
        mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(producao))
                .andExpect(status().isBadRequest());
    }

    // f) os endpoints retornam o código HTTP adequado
    @Test
    void versaoRetorna200() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").isNotEmpty());
    }

    @Test
    void maquinaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/maquinas/999999")).andExpect(status().isNotFound());
        mockMvc.perform(put("/maquinas/999999").contentType(MediaType.APPLICATION_JSON).content(MAQUINA))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/maquinas/999999")).andExpect(status().isNotFound());
    }

    @Test
    void atualizaMaquina() throws Exception {
        long id = cadastrarMaquina();
        String alterada = """
                {"nome": "Máquina CNC 01", "tipo": "CNC", "setor": "Usinagem", "status": "em manutenção"}
                """;
        mockMvc.perform(put("/maquinas/" + id).contentType(MediaType.APPLICATION_JSON).content(alterada))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    void removeMaquina() throws Exception {
        long id = cadastrarMaquina();
        mockMvc.perform(delete("/maquinas/" + id)).andExpect(status().isOk());
        mockMvc.perform(get("/maquinas/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void naoReaproveitaIdDeMaquinaRemovidaComProducao() throws Exception {
        long id = cadastrarMaquina();
        String producao = """
                {"maquinaId": %d, "consumoKw": 3.0, "horarioAcionamento": "07:00", "pecasProduzidas": 10}
                """.formatted(id);
        mockMvc.perform(post("/producao").contentType(MediaType.APPLICATION_JSON).content(producao));
        mockMvc.perform(delete("/maquinas/" + id));

        long novoId = cadastrarMaquina();
        assertTrue(novoId > id);
    }

    private long cadastrarMaquina() throws Exception {
        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON).content(MAQUINA))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }
}
