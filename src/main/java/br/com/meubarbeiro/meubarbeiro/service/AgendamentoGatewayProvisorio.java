package br.com.meubarbeiro.meubarbeiro.service;

import org.springframework.stereotype.Component;

@Component
public class AgendamentoGatewayProvisorio implements AgendamentoGateway {
    
    @Override
    public boolean existeAgendamentoParaUnidade(Long unidadeId) {
        return false;
    }

}
