package br.com.bibliotecajogos.exception;

/** Gera HTTP 409 (registro duplicado ou em uso). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
