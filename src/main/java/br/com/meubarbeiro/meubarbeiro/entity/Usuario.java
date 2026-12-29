package br.com.meubarbeiro.meubarbeiro.entity;

import java.util.Locale;

import br.com.meubarbeiro.meubarbeiro.enums.Papel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 150)
    private String nome;
    
    @Column(nullable=false, length = 150)
    private String email;
    
    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private Papel papel;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "unidade_id", nullable = true)
    private Unidade unidade;
    
    @Column(nullable = false)
    private boolean ativo;

    protected Usuario() {}

    public Usuario(String nome, String email, String telefone, Papel papel, Unidade unidade) {
        this.validarPapelGerente(papel, unidade);
        this.nome = nome;
        this.email = normalizarEmail(email);
        this.telefone = telefone;
        this.papel = papel;
        this.unidade = unidade;
        this.ativo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizarEmail(email);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Papel getPapel() {
        return papel;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    private void validarPapelGerente(Papel papel, Unidade unidade) {
        if (papel == Papel.GERENTE_UNIDADE && unidade == null) {
            throw new IllegalArgumentException("Gerente de unidade deve estar associado a uma unidade");
        }
    }

    private String normalizarEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
