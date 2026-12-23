package br.com.meubarbeiro.meubarbeiro.service;

import br.com.meubarbeiro.meubarbeiro.dto.request.UnidadeRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.mapper.UnidadeMapper;
import br.com.meubarbeiro.meubarbeiro.repository.UnidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnidadeService {
    private final UnidadeRepository repository;
    private final UnidadeMapper mapper;

    public UnidadeService(UnidadeRepository repository, UnidadeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public UnidadeResponse criar(UnidadeRequest unidadeRequest){
        Unidade nova = mapper.paraEntidade(unidadeRequest);
        Unidade salva = repository.save(nova);
        return mapper.paraResponse(salva);
    }
}
