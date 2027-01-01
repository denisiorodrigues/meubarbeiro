package br.com.meubarbeiro.meubarbeiro.service;

import br.com.meubarbeiro.meubarbeiro.enums.Papel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.meubarbeiro.meubarbeiro.dto.request.GerenteRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.GerenteResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.entity.Usuario;
import br.com.meubarbeiro.meubarbeiro.exception.RecursoNaoEncontradoException;
import br.com.meubarbeiro.meubarbeiro.exception.RegraDeNegocioException;
import br.com.meubarbeiro.meubarbeiro.mapper.GerenteMapper;
import br.com.meubarbeiro.meubarbeiro.repository.UnidadeRepository;
import br.com.meubarbeiro.meubarbeiro.repository.UsuarioRepository;

@Service
public class GerenteService {

    private final UnidadeRepository unidadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final GerenteMapper gerenteMapper;

    public GerenteService(UnidadeRepository unidadeRepository, UsuarioRepository usuarioRepository, GerenteMapper gerenteMapper) {
        this.unidadeRepository = unidadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.gerenteMapper = gerenteMapper;
    }

    @Transactional
    public GerenteResponse criar(Long unidadeId, GerenteRequest request) {
        Unidade unidade = unidadeRepository.findById(unidadeId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade não encontrada"));
        
        if(!unidade.isAtiva()) {
            throw new RegraDeNegocioException("Não é possível criar um gerente para uma unidade inativa.");
        }

        if(usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new RegraDeNegocioException("Já existe um usuário com este e-mail.");
        }

        Usuario gerente = gerenteMapper.paraEntidade(request, unidade);
        gerente = usuarioRepository.save(gerente);
        return gerenteMapper.paraResponse(gerente);
    }

    @Transactional(readOnly = true)
    public GerenteResponse buscar(Long id, Long unidadeId) {
        Usuario usuario = usuarioRepository.findByIdAndPapelAndUnidadeId(id, Papel.GERENTE_UNIDADE, unidadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gerente não econtrado"));

        return gerenteMapper.paraResponse(usuario);
    }
}
