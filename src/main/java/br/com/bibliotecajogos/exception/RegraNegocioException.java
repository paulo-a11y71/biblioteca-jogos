package br.com.bibliotecajogos.exception;

/** Gera HTTP 400 (violação de regra de negócio). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
