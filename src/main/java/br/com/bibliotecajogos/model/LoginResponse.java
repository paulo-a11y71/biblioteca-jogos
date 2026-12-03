package br.com.bibliotecajogos.model;

public record LoginResponse(String token, String tipo, long expiraEmSegundos, Usuario usuario) {
}
