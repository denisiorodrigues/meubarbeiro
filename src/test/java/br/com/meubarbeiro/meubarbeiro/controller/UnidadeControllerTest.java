package br.com.meubarbeiro.meubarbeiro.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.exception.RecursoNaoEncontradoException;
import br.com.meubarbeiro.meubarbeiro.exception.RegraDeNegocioException;
import br.com.meubarbeiro.meubarbeiro.service.UnidadeService;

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

    @Test
    void buscarPorIdRetorna200() throws Exception {
        when(service.buscar(1L))
                .thenReturn(new UnidadeResponse(1L, "Unidade Centro", "Rua A", "100", "Sala 2", "Centro",
                        "Fortaleza", "CE", "60000000", "+5585999999999", true));

        mvc.perform(get("/api/unidades/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Unidade Centro"));
    }

    @Test
    void buscarPorIdInexistenteRetorna404() throws Exception {
        when(service.buscar(99L)).thenThrow(new RecursoNaoEncontradoException("Unidade 99 não encontrada"));

        mvc.perform(get("/api/unidades/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listaRetorna200ComLista() throws Exception {
        Page<UnidadeResponse> pagina = new PageImpl<>(List.of(
                new UnidadeResponse(1L, "Centro", "R1", "1", null, "B1", "C1", "CE", "60000000", "111", true),
                new UnidadeResponse(2L, "Norte", "R2", "2", null, "B2", "C2", "CE", "60000001", "222", true)));

        when(service.listar(any(Pageable.class))).thenReturn(pagina);

        mvc.perform(get("/api/unidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].nome").value("Centro"));
    }

    @Test
    void atualizaExistenteRetorna200() throws Exception {
        when(service.atualizar(any(Long.class), any())).thenReturn(new UnidadeResponse(
                1L, "Unidade Atualizada", "Rua B", "200", "Sala 3",
                "Aldeota", "Fortaleza", "CE", "60000001", "+5585998887777", true));

        mvc.perform(put("/api/unidades/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Unidade Atualizada"));
    }

    @Test
    void atualizarInexistenteRetorna404() throws Exception {
        when(service.atualizar(any(Long.class), any()))
                .thenThrow(new RecursoNaoEncontradoException("Unidade 99 não encontrada"));

        mvc.perform(put("/api/unidades/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void desativarRetorna204() throws Exception {
        mvc.perform(patch("/api/unidades/1/desativar"))
                .andExpect(status().isNoContent());
    }

    /**
     * (Imports: static ...MockMvcRequestBuilders.patch e static
     * org.mockito.Mockito.doThrow.)
     * Detalhe pra fixar: como desativar é void, o padrão when(...).thenReturn(...)
     * não serve —
     * pra mockar o lançamento de um void, usa-se
     * doThrow(...).when(service).desativar(1L)
     */
    @Test
    void desativarComAgendamentoRetorna409() throws Exception {

        doThrow(new RegraDeNegocioException("RN12."))
                .when(service).desativar(1L);

        mvc.perform(patch("/api/unidades/1/desativar"))
                .andExpect(status().isConflict());
    }

    @Test
    void ufMinusculaRetorna400() throws Exception {
        String jsonComUfInvalido = JSON_VALIDO.replace("\"CE\"", "\"ce\"");
        mvc.perform(post("/api/unidades").contentType(MediaType.APPLICATION_JSON).content(jsonComUfInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("uf")));
    }

    @Test
    void ufComNumeroRetorna400() throws Exception {
        String jsonComUfInvalido = JSON_VALIDO.replace("\"CE\"", "\"C1\"");
        mvc.perform(post("/api/unidades").contentType(MediaType.APPLICATION_JSON).content(jsonComUfInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("uf")));
    }

    @Test
    void telefoneComLetrasRetorna400() throws Exception {
        String jsonComTelefoneInvalido = JSON_VALIDO.replace("\"+5585999999999\"", "\"+55859abcde\"");
        mvc.perform(post("/api/unidades")
                    .contentType(MediaType.APPLICATION_JSON).content(jsonComTelefoneInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("telefone")));
    }

    @Test
    void telefoneSemCodigoInternacionalRetorna400() throws Exception {
        String jsonComTelefoneInvalido = JSON_VALIDO.replace("\"+5585999999999\"", "\"85999999999\"");
        mvc.perform(post("/api/unidades")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonComTelefoneInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("telefone")));
    }
}