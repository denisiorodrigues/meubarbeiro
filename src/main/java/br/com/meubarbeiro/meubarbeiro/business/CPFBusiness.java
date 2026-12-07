package br.com.meubarbeiro.meubarbeiro.business;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class CPFBusiness {

    public @NonNull String vaidar(String cpf){
        if(isValidos(cpf)){
            return String.format("CPF %s válido.", cpf);
        }

        return String.format("CPF %s inválido.",cpf);
    }

    private Boolean isValidos(String cpf){
        if (cpf == null) {
            return false;
        }

        cpf = cpf.replaceAll("[^0-9]", "");

        if(cpf.length() != 11){
            return false;
        }

        // Rejeita CPFs com todos os dígitos iguais
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }
        int primeiroDigito = calcularDigito(cpf, 9);
        int segundoDigito = calcularDigito(cpf, 10);

        return primeiroDigito == cpf.charAt(9) - '0'
                && segundoDigito == cpf.charAt(10) - '0';
    }

    private int calcularDigito(String numeros, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            int peso = tamanho + 1 - i;
            soma += (numeros.charAt(i) - '0') * peso;
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
