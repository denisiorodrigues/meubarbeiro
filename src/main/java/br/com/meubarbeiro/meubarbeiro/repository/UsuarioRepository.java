package br.com.meubarbeiro.meubarbeiro.repository;

import br.com.meubarbeiro.meubarbeiro.enums.Papel;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.meubarbeiro.meubarbeiro.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Usuario> findByIdAndPapelAndUnidadeId(Long id, Papel papel, Long unidadeId);
}
