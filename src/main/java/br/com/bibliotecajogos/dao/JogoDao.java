package br.com.bibliotecajogos.dao;

import br.com.bibliotecajogos.model.Jogo;
import br.com.bibliotecajogos.model.JogoRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JogoDao {

    /** Os gêneros são carregados à parte (GeneroDao.findByJogoId). */
    private static final RowMapper<Jogo> MAPPER = (rs, n) -> new Jogo(
            rs.getLong("id"),
            rs.getString("titulo"),
            rs.getString("desenvolvedora"),
            rs.getInt("ano_lancamento"),
            rs.getString("plataforma"),
            rs.getString("descricao"),
            List.of(),
            DaoUtils.data(rs, "criado_em"));

    private final JdbcTemplate jdbc;

    public JogoDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Lista jogos com filtros opcionais (qualquer parâmetro pode ser nulo). */
    public List<Jogo> findAll(String titulo, String plataforma, Long generoId) {
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT j.* FROM jogos j LEFT JOIN jogo_genero jg ON jg.jogo_id = j.id WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (titulo != null && !titulo.isBlank()) {
            sql.append(" AND LOWER(j.titulo) LIKE ?");
            params.add("%" + titulo.trim().toLowerCase() + "%");
        }
        if (plataforma != null && !plataforma.isBlank()) {
            sql.append(" AND LOWER(j.plataforma) = ?");
            params.add(plataforma.trim().toLowerCase());
        }
        if (generoId != null) {
            sql.append(" AND jg.genero_id = ?");
            params.add(generoId);
        }
        sql.append(" ORDER BY j.titulo");

        return jdbc.query(sql.toString(), MAPPER, params.toArray());
    }

    public Optional<Jogo> findById(Long id) {
        return jdbc.query("SELECT * FROM jogos WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existsTituloPlataforma(String titulo, String plataforma, Long ignorarId) {
        Integer total = jdbc.queryForObject("""
                SELECT COUNT(*) FROM jogos
                WHERE LOWER(titulo) = LOWER(?) AND LOWER(plataforma) = LOWER(?) AND id <> ?
                """, Integer.class, titulo, plataforma, ignorarId);
        return total != null && total > 0;
    }

    public Long insert(JogoRequest j) {
        return DaoUtils.inserir(jdbc, """
                INSERT INTO jogos (titulo, desenvolvedora, ano_lancamento, plataforma, descricao)
                VALUES (?, ?, ?, ?, ?)
                """, j.titulo(), j.desenvolvedora(), j.anoLancamento(), j.plataforma(), j.descricao());
    }

    public int update(Long id, JogoRequest j) {
        return jdbc.update("""
                UPDATE jogos SET titulo = ?, desenvolvedora = ?, ano_lancamento = ?, plataforma = ?, descricao = ?
                WHERE id = ?
                """, j.titulo(), j.desenvolvedora(), j.anoLancamento(), j.plataforma(), j.descricao(), id);
    }

    public int delete(Long id) {
        return jdbc.update("DELETE FROM jogos WHERE id = ?", id);
    }

    /** Substitui todos os gêneros do jogo (tabela associativa jogo_genero). */
    public void replaceGeneros(Long jogoId, List<Long> generoIds) {
        jdbc.update("DELETE FROM jogo_genero WHERE jogo_id = ?", jogoId);
        jdbc.batchUpdate("INSERT INTO jogo_genero (jogo_id, genero_id) VALUES (?, ?)",
                generoIds, generoIds.size(), (ps, generoId) -> {
                    ps.setLong(1, jogoId);
                    ps.setLong(2, generoId);
                });
    }
}
