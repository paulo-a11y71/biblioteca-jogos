package br.com.bibliotecajogos.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarAvaliacaoRequest(
        @NotNull(message = "A nota é obrigatória")
        @Min(value = 1, message = "A nota mínima é 1")
        @Max(value = 10, message = "A nota máxima é 10")
        Integer nota,
        @Size(max = 1000, message = "O comentário deve ter no máximo 1000 caracteres")
        String comentario) {
}
