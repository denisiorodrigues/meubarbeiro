package br.com.meubarbeiro.meubarbeiro.mapper;

import org.springframework.stereotype.Component;

import br.com.meubarbeiro.meubarbeiro.dto.request.GerenteRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.GerenteResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.entity.Usuario;
import br.com.meubarbeiro.meubarbeiro.enums.Papel;

@Component
public class GerenteMapper {

    public GerenteResponse paraResponse(Usuario gerente) {
        return new GerenteResponse(gerente.getId(), gerente.getNome(), gerente.getEmail(), gerente.getTelefone(), 
                                   gerente.getUnidade().getNome(), gerente.getUnidade().getId(), gerente.isAtivo());
    }
    
    public Usuario paraEntidade(GerenteRequest request, Unidade unidade) {
        return new Usuario(request.nome(), request.email(), request.telefone(), Papel.GERENTE_UNIDADE, unidade);
    }
}
