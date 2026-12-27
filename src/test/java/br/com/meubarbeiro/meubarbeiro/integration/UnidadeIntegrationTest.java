package br.com.meubarbeiro.meubarbeiro.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UnidadeIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mockMvc;

    @Test
    void criarBuscaEAtualizaPersistindoNoBanco() throws Exception {
         String original = """
            {
              "nome": "Unidade Centro",
              "logradouro": "Rua A",
              "numero": "100",
              "complemento": "Sala 2",
              "bairro": "Centro",
              "cidade": "Fortaleza",
              "uf": "CE",
              "cep": "60000000",
              "telefone": "+5585999999999"
            }
            """;

        String location = mockMvc.perform(post("/api/unidades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(original))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.ativa").value(true))
                .andReturn().getResponse().getHeader("Location");

        String id = location.substring(location.lastIndexOf("/") + 1);

        mockMvc.perform(get("/api/unidades/{id}" , id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Unidade Centro"))
                .andExpect(jsonPath("$.cidade").value("Fortaleza"))
                .andExpect(jsonPath("$.complemento").value("Sala 2"))
                .andExpect(jsonPath("$.ativa").value(true));

        String alterado = original
                            .replace("Unidade Centro", "Unidade Alterada")
                            .replace("60000000", "60336100");
        
        mockMvc.perform(put("/api/unidades/{id}" , id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(alterado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Unidade Alterada"))
                .andExpect(jsonPath("$.cep").value("60336100"));

        mockMvc.perform(get("/api/unidades/{id}" , id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Unidade Alterada"))
                .andExpect(jsonPath("$.cep").value("60336100"));
    }

}
