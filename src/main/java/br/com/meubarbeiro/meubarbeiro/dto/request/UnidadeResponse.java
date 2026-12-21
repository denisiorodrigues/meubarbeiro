package br.com.meubarbeiro.meubarbeiro.dto.request;

public record UnidadeResponse(
        Long id,
        String nome,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        String cep,
        String telefone,
        boolean ativa
) {
}
