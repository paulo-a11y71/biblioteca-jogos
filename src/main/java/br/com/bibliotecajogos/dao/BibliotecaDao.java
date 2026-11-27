package br.com.bibliotecajogos.dao;

import br.com.bibliotecajogos.model.BibliotecaItem;
import br.com.bibliotecajogos.model.StatusJogo;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BibliotecaDao {

    private static final String BASE = """
            SELECT b.id, b.usuario_id, b.jogo_id, j.titulo AS jogo_titulo,
                   b.status, b.horas_jogadas, b.adicionado_em
            FROM biblioteca b JOIN jogos j ON j.id = b.jogo_id
            """;

    private static final RowMapper<BibliotecaItem> MAPPER = (rs, n) -> new BibliotecaItem(
            rs.getLong("id"),
            rs.getLong("usuario_id"),
            rs.getLong("jogo_id"),
            rs.getString("jogo_titulo"),
            StatusJogo.valueOf(rs.getString("status")),
            rs.getDouble("horas_jogadas"),
            DaoUtils.data(rs, "adicionado_em"));

    private final JdbcTemplate jdbc;

    public BibliotecaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<BibliotecaItem> findByUsuario(Long usuarioId, StatusJogo status) {
        StringBuilder sql = new StringBuilder(BASE).append(" WHERE b.usuario_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(usuarioId);
        if (status != null) {
            sql.append(" AND b.status = ?");
            params.add(status.name());
        }
        sql.append(" ORDER BY j.titulo");
        return jdbc.query(sql.toString(), MAPPER, params.toArray());
    }

    public Optional<BibliotecaItem> findById(Long id) {
        return jdbc.query(BASE + " WHERE b.id = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<BibliotecaItem> findByUsuarioAndJogo(Long usuarioId, Long jogoId) {
        return jdbc.query(BASE + " WHERE b.usuario_id = ? AND b.jogo_id = ?", MAPPER, usuarioId, jogoId)
                .stream().findFirst();
    }

    public Long insert(Long usuarioId, Long jogoId, StatusJogo status, Double horas) {
        return DaoUtils.inserir(jdbc,
                "INSERT INTO biblioteca (usuario_id, jogo_id, status, horas_jogadas) VALUES (?, ?, ?, ?)",
                usuarioId, jogoId, status.name(), horas);
    }

    public int update(Long id, StatusJogo status, Double horas) {
        return jdbc.update("UPDATE biblioteca SET status = ?, horas_jogadas = ? WHERE id = ?",
                status.name(), horas, id);
    }

    public int delete(Long id) {
        return jdbc.update("DELETE FROM biblioteca WHERE id = ?", id);
    }
}
