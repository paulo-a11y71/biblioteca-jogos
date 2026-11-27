package br.com.bibliotecajogos.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResposta(
        int status,
        String erro,
        String mensagem,
        List<String> detalhes,
        LocalDateTime timestamp) {
}
