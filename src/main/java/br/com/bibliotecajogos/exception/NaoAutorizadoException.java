package br.com.bibliotecajogos.exception;

/** Gera HTTP 401 (sem token, token inválido/expirado ou login incorreto). */
public class NaoAutorizadoException extends RuntimeException {
    public NaoAutorizadoException(String mensagem) {
        super(mensagem);
    }
}
