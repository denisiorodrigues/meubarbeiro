package br.com.meubarbeiro.meubarbeiro.service;

import br.com.meubarbeiro.meubarbeiro.dto.request.UnidadeRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Endereco;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.exception.RecursoNaoEncontradoException;
import br.com.meubarbeiro.meubarbeiro.exception.RegraDeNegocioException;
import br.com.meubarbeiro.meubarbeiro.mapper.UnidadeMapper;
import br.com.meubarbeiro.meubarbeiro.repository.UnidadeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnidadeServiceTest {
    
    @Mock UnidadeRepository repository;
    @Mock AgendamentoGateway agendamentoGateway;

    UnidadeMapper mapper = new UnidadeMapper();
    UnidadeService service;

    @BeforeEach
    void setup(){
        service = new UnidadeService(repository, mapper, agendamentoGateway);
    }

    @Test
    void criaUnidadeQueNasceAtiva() {
        UnidadeRequest request = new UnidadeRequest(
            "Unidade Centro", "Rua a", "100", null,
            "Centro","Fortaleza", "CE", "60000000", "85999999999"
        );

        //O when(...).thenAnswer(...) ensina o mock: "quando chamarem save, devolva o mesmo objeto que recebeu".
        // Isso evita tocar no banco — o teste roda em milissegundos.
        when(repository.save(any(Unidade.class))).thenAnswer(inv -> inv.getArgument(0));

        UnidadeResponse response = service.criar(request);

        assertThat(response.nome()).isEqualTo("Unidade Centro");
        assertThat(response.cidade()).isEqualTo("Fortaleza");
        assertThat(response.complemento()).isNull();
        assertThat(response.ativa()).isTrue();
        verify(repository).save(any(Unidade.class));
    }

    @Test
    void mapeiaTodosOsCamposInclusiveComplemento() {
        UnidadeRequest req = new UnidadeRequest(
                "Unidade Centro", "Rua A", "100", "Sala 2", "Centro",
                "Fortaleza", "CE", "60000000", "85999999999");

        when(repository.save(any(Unidade.class))).thenAnswer(inv -> inv.getArgument(0));

        UnidadeResponse resp = service.criar(req);

        assertThat(resp.complemento()).isEqualTo("Sala 2");
        assertThat(resp.logradouro()).isEqualTo("Rua A");
        assertThat(resp.uf()).isEqualTo("CE");
    }

    @Test
    void buscarExistenteRetornaUnidade(){
        Unidade unidade = new Unidade("Unidade Centro", "85999999999",
                new Endereco("Rua A", "100", "Sala 2", "Centro","Fortaleza", "CE", "60000000"));

        when(repository.findById(1L)).thenReturn(Optional.of(unidade));

        UnidadeResponse response = service.buscar(1L);

        assertThat(response.nome()).isEqualTo("Unidade Centro");
    }

    @Test
    void buscarInexistenteLancaNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void listarRetornaTodasMapeadas() {
        Unidade u1 = new Unidade("Centro", "111",
                new Endereco("R1", "1", null, "B1", "C1", "CE", "60000000"));
        Unidade u2 = new Unidade("Norte", "222",
                new Endereco("R2", "2", null, "B2", "C2", "CE", "60000001"));
        
        Pageable pageable = PageRequest.of(0, 20);
        
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(u1, u2)));

        assertThat(service.listar(pageable))
                .extracting(UnidadeResponse::nome)
                .containsExactly("Centro", "Norte");
    }

    @Test
    void atualizaUnidadeExistente() {
        Endereco enderecoExistente = new Endereco("Rua A", "100", "Sala 2", "Centro", "Fortaleza", "CE", "60000000");
        Unidade unidadeExistente = new Unidade("Unidade Centro", "+5585999999999", enderecoExistente);
        UnidadeRequest requestAtualizado = new UnidadeRequest(
                "Unidade Atualizada", "+5585998887777", "Rua B", "200", "Sala 3",
                "Aldeota", "Fortaleza", "CE", "60000001");

        when(repository.findById(1L)).thenReturn(Optional.of(unidadeExistente));
        
        UnidadeResponse responseAtualizado = service.atualizar(1L, requestAtualizado);

        assertThat(responseAtualizado.nome()).isEqualTo("Unidade Atualizada");
        assertThat(unidadeExistente.getNome()).isEqualTo("Unidade Atualizada");
    }

    @Test
    void atualizarInexistenteLancaNaoEncontrado() throws Exception{
        when(repository.findById(99L)).thenReturn(Optional.empty());

        UnidadeRequest requestAtualizado = new UnidadeRequest(
                "Unidade Atualizada", "+5585998887777", "Rua B", "200", "Sala 3",
                "Aldeota", "Fortaleza", "CE", "60000001");

        assertThatThrownBy(() -> service.atualizar(99L, requestAtualizado))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void desativaQuandoNaoHaAgendamentoFuturo() throws Exception {
        Unidade unidade = new Unidade("Unidade Centro", "+5585999999999",
                new Endereco("Rua A", "100", "Sala 2", "Centro","Fortaleza", "CE", "60000000"));

        when(repository.findById(1L)).thenReturn(Optional.of(unidade));
        when(agendamentoGateway.existeAgendamentoParaUnidade(1L)).thenReturn(false);

        service.desativar(1L);

        assertThat(unidade.isAtiva()).isFalse();
    }

    @Test
    void naoDesativaQuandoHaAgendamentoFuturo() throws Exception {
        Unidade unidade = new Unidade("Unidade Centro", "+5585999999999",
                new Endereco("Rua A", "100", "Sala 2", "Centro","Fortaleza", "CE", "60000000"));
        
        when(repository.findById(1L)).thenReturn(Optional.of(unidade));
        when(agendamentoGateway.existeAgendamentoParaUnidade(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.desativar(1L))
            .isInstanceOf(RegraDeNegocioException.class);
        
            assertThat(unidade.isAtiva()).isTrue();
    }

    @Test
    void desativarInexistenteLancaNaoEncontrado() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.desativar(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
