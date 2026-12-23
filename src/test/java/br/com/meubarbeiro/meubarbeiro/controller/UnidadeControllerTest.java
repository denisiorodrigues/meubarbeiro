package br.com.meubarbeiro.meubarbeiro.controller;

import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.service.UnidadeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UnidadeController.class)
class UnidadeControllerTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    UnidadeService service;

    private static final String JSON_VALIDO = """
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

    @Test
    void cadastraRetorna201ComIdEAtiva() throws Exception {
        when(service.criar(any())).thenReturn(new UnidadeResponse(
                1L, "Unidade Centro", "Rua A", "100", "Sala 2",
                "Centro", "Fortaleza", "CE", "60000000", "+5585999999999", true));

        mvc.perform(post("/api/unidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/unidades/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ativa").value(true));
    }

    @Test
    void corpoVazioRetorna400ComCampos() throws Exception {
        mvc.perform(post("/api/unidades")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos").isNotEmpty());
    }

    @Test
    void ufComTamanhoErradoRetorna400() throws Exception {
       String jsonComUfInvalido = JSON_VALIDO.replace("\"CE\"", "\"CEA\"");
       mvc.perform(post("/api/unidades").contentType(MediaType.APPLICATION_JSON).content(jsonComUfInvalido))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("uf")));
    }

    @Test
    void cepForaDoFormatoRetorna400() throws Exception {
        String jsonComCepInvalido = JSON_VALIDO.replace("\"60000000\"", "\"6000\"");
        mvc.perform(post("/api/unidades")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonComCepInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("cep")));
    }

    @Test
    void ufECepInvalidosListamAmbosOsCampos() throws Exception {
        String jsonComCepEUfInvalidos = JSON_VALIDO.replace("\"CE\"", "\"CEA\"")
                .replace("\"60000000\"", "\"6000\"");

        mvc.perform(post("/api/unidades")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonComCepEUfInvalidos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("uf", "cep")));
    }
}