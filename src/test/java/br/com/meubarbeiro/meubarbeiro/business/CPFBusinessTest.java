package br.com.meubarbeiro.meubarbeiro.business;

import org.junit.jupiter.api.Test;

public class CPFBusinessTest {

    private final CPFBusiness cpfBusiness = new CPFBusiness();

    @Test
    void cpfInvalidoTest(){
        String cpf = "098.765.432-11";
        String mensagemEsperada = String.format("CPF %s inválido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }

    @Test
    void cpfIValidoTest(){
        String cpf = "529.982.247-25";
        String mensagemEsperada = String.format("CPF %s válido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }

    @Test
    void cpfInvalidoComLetraTest(){
        String cpf = "098.765.432-1a";
        String mensagemEsperada = String.format("CPF %s inválido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }

    @Test
    void cpfInvalidoCoDigitoAMaisTest(){
        String cpf = "098.765.432-1a";
        String mensagemEsperada = String.format("CPF %s inválido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }

    @Test
    void cpfVazioInvalido(){
        String cpf = null;
        String mensagemEsperada = String.format("CPF %s inválido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }

    @Test
    void cpfTodosOsDigitosIguaisInvalido(){
        String cpf = "111.111.111-11";
        String mensagemEsperada = String.format("CPF %s inválido.", cpf);
        String mensagem = cpfBusiness.vaidar(cpf);
        assert mensagem.equals(mensagemEsperada);
    }
}
