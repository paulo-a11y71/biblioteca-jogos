package br.com.bibliotecajogos.dao;

import br.com.bibliotecajogos.model.Avaliacao;
import br.com.bibliotecajogos.model.ResumoAvaliacoes;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AvaliacaoDao {

    private static final String BASE = """
            SELECT a.id, a.jogo_id, a.usuario_id, u.nome AS usuario_nome,
                   a.nota, a.comentario, a.criado_em
            FROM avaliacoes a JOIN usuarios u ON u.id = a.usuario_id
            """;

    private static final RowMapper<Avaliacao> MAPPER = (rs, n) -> new Avaliacao(
            rs.getLong("id"),
            rs.getLong("jogo_id"),
            rs.getLong("usuario_id"),
            rs.getString("usuario_nome"),
            rs.getInt("nota"),
            rs.getString("comentario"),
            DaoUtils.data(rs, "criado_em"));

    private final JdbcTemplate jdbc;

    public AvaliacaoDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Avaliacao> findByJogo(Long jogoId) {
        return jdbc.query(BASE + " WHERE a.jogo_id = ? ORDER BY a.criado_em DESC, a.id DESC", MAPPER, jogoId);
    }

    public Optional<Avaliacao> findById(Long id) {
        return jdbc.query(BASE + " WHERE a.id = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existsByUsuarioAndJogo(Long usuarioId, Long jogoId) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM avaliacoes WHERE usuario_id = ? AND jogo_id = ?",
                Integer.class, usuarioId, jogoId);
        return total != null && total > 0;
    }

    public Long insert(Long jogoId, Long usuarioId, Integer nota, String comentario) {
        return DaoUtils.inserir(jdbc,
                "INSERT INTO avaliacoes (jogo_id, usuario_id, nota, comentario) VALUES (?, ?, ?, ?)",
                jogoId, usuarioId, nota, comentario);
    }

    public int update(Long id, Integer nota, String comentario) {
        return jdbc.update("UPDATE avaliacoes SET nota = ?, comentario = ? WHERE id = ?", nota, comentario, id);
    }

    public int delete(Long id) {
        return jdbc.update("DELETE FROM avaliacoes WHERE id = ?", id);
    }

    public ResumoAvaliacoes resumo(Long jogoId) {
        return jdbc.queryForObject(
                "SELECT COALESCE(AVG(nota), 0) AS media, COUNT(*) AS total FROM avaliacoes WHERE jogo_id = ?",
                (rs, n) -> new ResumoAvaliacoes(
                        jogoId,
                        Math.round(rs.getDouble("media") * 100.0) / 100.0,
                        rs.getLong("total")),
                jogoId);
    }
}
