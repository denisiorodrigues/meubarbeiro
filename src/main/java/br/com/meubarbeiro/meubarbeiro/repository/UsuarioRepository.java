package br.com.meubarbeiro.meubarbeiro.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.meubarbeiro.meubarbeiro.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
