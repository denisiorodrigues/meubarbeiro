package br.com.meubarbeiro.meubarbeiro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UnidadeRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 200) String logradouro,
        @NotBlank @Size(max = 10) String numero,
        @Size(max = 100) String complemento,
        @NotBlank @Size(max = 100) String bairro,
        @NotBlank @Size(max = 100) String cidade,
        @NotBlank @Size(min = 2, max = 2, message = "deve ter exatamento 2 caracteres") String uf,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "deve conter 8 digitos") String cep,
        @NotBlank @Size(max = 20) String telefone
) { }
