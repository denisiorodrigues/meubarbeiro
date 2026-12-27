package br.com.meubarbeiro.meubarbeiro.service;

import br.com.meubarbeiro.meubarbeiro.dto.request.UnidadeRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.exception.RecursoNaoEncontradoException;
import br.com.meubarbeiro.meubarbeiro.exception.RegraDeNegocioException;
import br.com.meubarbeiro.meubarbeiro.mapper.UnidadeMapper;
import br.com.meubarbeiro.meubarbeiro.repository.UnidadeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UnidadeService {
    private final UnidadeRepository repository;
    private final UnidadeMapper mapper;
    private final AgendamentoGateway agendamentoGateway;

    public UnidadeService(UnidadeRepository repository, UnidadeMapper mapper, AgendamentoGateway agendamentoGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.agendamentoGateway = agendamentoGateway;
    }

    @Transactional
    public UnidadeResponse criar(UnidadeRequest unidadeRequest){
        Unidade nova = mapper.paraEntidade(unidadeRequest);
        Unidade salva = repository.save(nova);
        return mapper.paraResponse(salva);
    }

    @Transactional(readOnly = true)
    public Page<UnidadeResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResponse );
    }

    @Transactional
    public UnidadeResponse buscar(Long id) {
        return mapper.paraResponse(buscarEntidade(id));
    }

    /**
     * Dirty checking na prática, e é o ponto mais importante desta etapa. 
     * Note o que não tem: não há repository.save(u). 
     * Por quê? O buscarEntidade trouxe a u de dentro da transação (@Transactional), então ela é uma entidade gerenciada — o Hibernate está "vigiando" ela.
     * Quando o mapper.atualizar muda o nome, o telefone e o endereço, o Hibernate percebe a diferença e, no commit da transação, dispara o UPDATE sozinho.
     * Você descreve a mudança no objeto; o framework persiste. E o buscarEntidade reaproveitado te dá o 404 de graça se o id não existir.
     */
    @Transactional
    public UnidadeResponse atualizar(Long id, UnidadeRequest unidadeRequest) {
        Unidade unidade = buscarEntidade(id);
        mapper.atualizar(unidade, unidadeRequest);
        return mapper.paraResponse(unidade);
    }

    @Transactional
    public UnidadeResponse desativar(Long id) {
        Unidade unidade = buscarEntidade(id);
        if(agendamentoGateway.existeAgendamentoParaUnidade(id)){
            throw new RegraDeNegocioException("unidade possui agendamentos futuros em aberto e não pode ser desativada.");
        }
        
        unidade.desativar();
        return mapper.paraResponse(unidade);
    }

    private Unidade buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade " + id + " não encontrada"));
    }
}
