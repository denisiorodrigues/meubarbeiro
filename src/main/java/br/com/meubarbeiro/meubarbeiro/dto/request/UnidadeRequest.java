package br.com.meubarbeiro.meubarbeiro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UnidadeRequest(
        @NotBlank @Size(min= 3, max = 150) String nome,
        @NotBlank @Size(max = 200) String logradouro,
        @NotBlank @Size(max = 10) String numero,
        @Size(max = 100) String complemento,
        @NotBlank @Size(max = 100) String bairro,
        @NotBlank @Size(max = 100) String cidade,
        @NotBlank @Pattern(regexp = "[A-Z]{2}", message = "deve ter exatamente 2 letras maiúsculas") String uf,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "deve conter 8 dígitos") String cep,
        @NotBlank @Pattern(regexp = "\\+[1-9]\\d{6,14}", message = "deve estar no formato internacional, ex.: +5585999999999") String telefone
) { }
