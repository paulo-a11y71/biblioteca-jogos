package br.com.bibliotecajogos.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Corpo recebido em POST/PUT de jogos. */
public record JogoRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String titulo,
        @NotBlank(message = "A desenvolvedora é obrigatória")
        @Size(max = 100, message = "A desenvolvedora deve ter no máximo 100 caracteres")
        String desenvolvedora,
        @NotNull(message = "O ano de lançamento é obrigatório")
        @Min(value = 1950, message = "O ano de lançamento deve ser a partir de 1950")
        Integer anoLancamento,
        @NotBlank(message = "A plataforma é obrigatória")
        @Size(max = 50, message = "A plataforma deve ter no máximo 50 caracteres")
        String plataforma,
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String descricao,
        @NotEmpty(message = "Informe ao menos um gênero")
        List<@NotNull(message = "Id de gênero não pode ser nulo") Long> generoIds) {
}
