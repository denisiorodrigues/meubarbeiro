package br.com.meubarbeiro.meubarbeiro.exception;

import br.com.meubarbeiro.meubarbeiro.controller.UnidadeController;
import br.com.meubarbeiro.meubarbeiro.service.UnidadeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UnidadeController.class)
public class GlobalExceptionHandlerTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    UnidadeService service;

    @Test
    void jsonMalFormatadoRetorna400() throws Exception {
        mvc.perform(post("/api/unidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Unidade Centro\",}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void corpoAusenteRetorna400() throws Exception {
        mvc.perform(post("/api/unidades")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void tipoDeConteudoNaoSuportadoRetorna415() throws Exception {
        mvc.perform(post("/api/unidades")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("asb"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void campoEmBrancoRetornoEmPortugues() throws Exception {
        mvc.perform(post("/api/unidades")
                        .header("Accept-Language", "en")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[?(@.campo == 'nome')].mensagem")
                        .value("não deve estar em branco"));
    }
}
