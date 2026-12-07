package br.com.meubarbeiro.meubarbeiro.restController;

import br.com.meubarbeiro.meubarbeiro.business.CPFBusiness;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CPFControllerTest {

    @Mock
    private CPFBusiness cpfBusiness;

    private CPFController cpfController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        cpfController = new CPFController(cpfBusiness);
        mockMvc = MockMvcBuilders.standaloneSetup(cpfController).build();
    }

    @Test
    void deveRetornarMensagemDeCpfValido() {
        String cpf = "529.982.247-25";
        String mensagem = String.format("CPF %s válido.", cpf);
        when(cpfBusiness.vaidar(cpf)).thenReturn(mensagem);

        String resultado = cpfController.validaCPF(cpf);

        assertEquals(mensagem, resultado);
        verify(cpfBusiness).vaidar(cpf);
    }

    @Test
    void deveRetornarMensagemDeCpfInvalido() {
        String cpf = "098.765.432-11";
        String mensagem = String.format("CPF %s inválido.", cpf);
        when(cpfBusiness.vaidar(cpf)).thenReturn(mensagem);

        String resultado = cpfController.validaCPF(cpf);

        assertEquals(mensagem, resultado);
        verify(cpfBusiness).vaidar(cpf);
    }

    @Test
    void deveDelegarOCpfExatamenteComoRecebidoParaOBusiness() {
        String cpf = "111.111.111-11";
        when(cpfBusiness.vaidar(cpf)).thenReturn("qualquer");

        cpfController.validaCPF(cpf);

        verify(cpfBusiness).vaidar(cpf);
    }

    @Test
    void deveResponderGetCpfComStatusOkEMensagemDoBusiness() throws Exception {
        String cpf = "529.982.247-25";
        String mensagem = String.format("CPF %s válido.", cpf);
        when(cpfBusiness.vaidar(cpf)).thenReturn(mensagem);

        mockMvc.perform(get("/cpf").contentType("text/plain;charset=UTF-8").content(cpf))
                .andExpect(status().isOk())
                .andExpect(content().string(mensagem));
    }

    @Test
    void deveResponderGetCpfComMensagemDeInvalidoParaCpfInvalido() throws Exception {
        String cpf = "098.765.432-11";
        String mensagem = String.format("CPF %s inválido.", cpf);
        when(cpfBusiness.vaidar(cpf)).thenReturn(mensagem);

        mockMvc.perform(get("/cpf").contentType("text/plain;charset=UTF-8").content(cpf))
                .andExpect(status().isOk())
                .andExpect(content().string(mensagem));
    }

    @Test
    void deveRetornarBadRequestQuandoCorpoNaoForEnviado() throws Exception {
        mockMvc.perform(get("/cpf"))
                .andExpect(status().is4xxClientError());
    }
}
