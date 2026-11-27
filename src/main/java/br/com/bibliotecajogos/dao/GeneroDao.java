package br.com.bibliotecajogos.dao;

import br.com.bibliotecajogos.model.Genero;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class GeneroDao {

    private static final RowMapper<Genero> MAPPER =
            (rs, n) -> new Genero(rs.getLong("id"), rs.getString("nome"));

    private final JdbcTemplate jdbc;

    public GeneroDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Genero> findAll() {
        return jdbc.query("SELECT id, nome FROM generos ORDER BY nome", MAPPER);
    }

    public Optional<Genero> findById(Long id) {
        return jdbc.query("SELECT id, nome FROM generos WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<Genero> findByNome(String nome) {
        return jdbc.query("SELECT id, nome FROM generos WHERE LOWER(nome) = LOWER(?)", MAPPER, nome)
                .stream().findFirst();
    }

    public List<Genero> findByJogoId(Long jogoId) {
        return jdbc.query("""
                SELECT g.id, g.nome FROM generos g
                JOIN jogo_genero jg ON jg.genero_id = g.id
                WHERE jg.jogo_id = ? ORDER BY g.nome
                """, MAPPER, jogoId);
    }

    public Long insert(Genero genero) {
        return DaoUtils.inserir(jdbc, "INSERT INTO generos (nome) VALUES (?)", genero.nome());
    }

    public int update(Long id, Genero genero) {
        return jdbc.update("UPDATE generos SET nome = ? WHERE id = ?", genero.nome(), id);
    }

    public int delete(Long id) {
        return jdbc.update("DELETE FROM generos WHERE id = ?", id);
    }

    public int countJogos(Long generoId) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM jogo_genero WHERE genero_id = ?", Integer.class, generoId);
        return total == null ? 0 : total;
    }
}
