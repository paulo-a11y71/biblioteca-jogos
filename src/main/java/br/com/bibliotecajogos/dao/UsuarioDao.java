package br.com.bibliotecajogos.dao;

import br.com.bibliotecajogos.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioDao {

    private static final RowMapper<Usuario> MAPPER = (rs, n) -> new Usuario(
            rs.getLong("id"), rs.getString("nome"), rs.getString("email"), DaoUtils.data(rs, "criado_em"));

    private final JdbcTemplate jdbc;

    public UsuarioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Usuario> findAll() {
        return jdbc.query("SELECT id, nome, email, criado_em FROM usuarios ORDER BY nome", MAPPER);
    }

    public Optional<Usuario> findById(Long id) {
        return jdbc.query("SELECT id, nome, email, criado_em FROM usuarios WHERE id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Optional<Usuario> findByEmail(String email) {
        return jdbc.query("SELECT id, nome, email, criado_em FROM usuarios WHERE LOWER(email) = LOWER(?)", MAPPER, email)
                .stream().findFirst();
    }

    public Long insert(Usuario usuario) {
        return DaoUtils.inserir(jdbc, "INSERT INTO usuarios (nome, email) VALUES (?, ?)",
                usuario.nome(), usuario.email());
    }

    public int update(Long id, Usuario usuario) {
        return jdbc.update("UPDATE usuarios SET nome = ?, email = ? WHERE id = ?",
                usuario.nome(), usuario.email(), id);
    }

    public int delete(Long id) {
        return jdbc.update("DELETE FROM usuarios WHERE id = ?", id);
    }

    public Long insert(Usuario usuario, String senhaHash) {
        return DaoUtils.inserir(jdbc, "INSERT INTO usuarios (nome, email, senha_hash) VALUES (?, ?, ?)",
                usuario.nome(), usuario.email(), senhaHash);
    }

    public Optional<String> findSenhaHashByEmail(String email) {
        return jdbc.query("SELECT senha_hash FROM usuarios WHERE LOWER(email) = LOWER(?)",
                (rs, n) -> rs.getString("senha_hash"), email).stream().filter(h -> h != null).findFirst();
    }
}
