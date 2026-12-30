package br.com.meubarbeiro.meubarbeiro.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GerenteRequest(
    @NotBlank @Size(min=3, max=150) String nome,
    @NotBlank @Email @Size(max=150) String email,
    @NotBlank @Size(min=10, max=20) String telefone
) {}
