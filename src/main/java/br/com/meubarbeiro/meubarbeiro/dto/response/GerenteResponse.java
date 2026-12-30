package br.com.meubarbeiro.meubarbeiro.dto.response;

public record GerenteResponse(
    Long id,
    String nome,
    String email,
    String telefone,
    String unidadeNome,
    Long unidadeId,
    boolean ativo
) { }
