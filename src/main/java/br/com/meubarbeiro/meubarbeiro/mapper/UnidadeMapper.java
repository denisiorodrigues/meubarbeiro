package br.com.meubarbeiro.meubarbeiro.mapper;

import br.com.meubarbeiro.meubarbeiro.dto.request.UnidadeRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Endereco;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import org.springframework.stereotype.Component;

@Component
public class UnidadeMapper {

    public Unidade paraEntidade(UnidadeRequest request){
        return new Unidade(request.nome(), request.telefone(), paraEndereco(request));
    }

    public UnidadeResponse paraResponse(Unidade unidade){
        Endereco endereco = unidade.getEndereco();
        return new UnidadeResponse(unidade.getId(), unidade.getNome(),
                endereco.getLogradouro(), endereco.getNumero(), endereco.getComplemento(),
                endereco.getBairro(), endereco.getCidade(), endereco.getUf(), endereco.getCep(),
                unidade.getTelefone(), unidade.isAtiva());
    }

    public void atualizar(Unidade unidade, UnidadeRequest request){
        unidade.setNome(request.nome());
        unidade.setTelefone(request.telefone());
        unidade.setEndereco(paraEndereco(request));
    }

    private Endereco paraEndereco(UnidadeRequest request){
        return new Endereco(request.logradouro(), request.numero(), request.complemento(),
                request.bairro(), request.cidade(), request.uf(), request.cep());
    }
}
