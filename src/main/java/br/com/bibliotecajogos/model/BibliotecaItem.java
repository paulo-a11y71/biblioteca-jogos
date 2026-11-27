package br.com.bibliotecajogos.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

/**
 * Jogo dentro da biblioteca de um usuário.
 * Em requisições, apenas usuarioId, jogoId, status e horasJogadas são usados;
 * id, jogoTitulo e adicionadoEm são preenchidos pela API.
 */
public record BibliotecaItem(
        Long id,
        @NotNull(message = "usuarioId é obrigatório") Long usuarioId,
        @NotNull(message = "jogoId é obrigatório") Long jogoId,
        String jogoTitulo,
        @NotNull(message = "status é obrigatório (QUERO_JOGAR, JOGANDO, ZERADO ou ABANDONADO)") StatusJogo status,
        @PositiveOrZero(message = "horasJogadas não pode ser negativa") Double horasJogadas,
        LocalDateTime adicionadoEm) {
}
