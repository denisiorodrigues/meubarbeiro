package br.com.meubarbeiro.meubarbeiro.exception;
/**
 * RuntimeException (não checada) — 
 * pelos mesmos dois motivos de sempre: sobe limpa sem try/catch, e o Spring faz rollback nela automaticamente.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}