package br.com.bibliotecajogos.model;

import java.time.LocalDateTime;
import java.util.List;

/** Jogo devolvido pela API (já com a lista de gêneros). */
public record Jogo(
        Long id,
        String titulo,
        String desenvolvedora,
        Integer anoLancamento,
        String plataforma,
        String descricao,
        List<Genero> generos,
        LocalDateTime criadoEm) {

    public Jogo comGeneros(List<Genero> novosGeneros) {
        return new Jogo(id, titulo, desenvolvedora, anoLancamento, plataforma, descricao, novosGeneros, criadoEm);
    }
}
