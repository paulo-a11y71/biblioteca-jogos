package br.com.bibliotecajogos.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Genero(
        Long id,
        @NotBlank(message = "O nome do gênero é obrigatório")
        @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
        String nome) {
}
