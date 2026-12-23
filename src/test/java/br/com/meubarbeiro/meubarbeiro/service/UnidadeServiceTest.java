package br.com.meubarbeiro.meubarbeiro.service;

import br.com.meubarbeiro.meubarbeiro.dto.request.UnidadeRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.UnidadeResponse;
import br.com.meubarbeiro.meubarbeiro.entity.Unidade;
import br.com.meubarbeiro.meubarbeiro.mapper.UnidadeMapper;
import br.com.meubarbeiro.meubarbeiro.repository.UnidadeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnidadeServiceTest {
    @Mock UnidadeRepository repository;

    UnidadeMapper mapper = new UnidadeMapper();
    UnidadeService service;

    @BeforeEach
    void setup(){
        service = new UnidadeService(repository, mapper);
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
}
