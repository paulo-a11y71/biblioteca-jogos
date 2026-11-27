package br.com.bibliotecajogos.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AtualizarBibliotecaRequest(
        @NotNull(message = "status é obrigatório (QUERO_JOGAR, JOGANDO, ZERADO ou ABANDONADO)") StatusJogo status,
        @PositiveOrZero(message = "horasJogadas não pode ser negativa") Double horasJogadas) {
}
