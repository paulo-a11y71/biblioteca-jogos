package br.com.bibliotecajogos.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Adiciona a coluna senha_hash em bancos criados antes da autenticação. */
@Component
public class MigracaoBanco implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    public MigracaoBanco(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer existe = jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'senha_hash'
                """, Integer.class);
        if (existe != null && existe == 0) {
            jdbc.execute("ALTER TABLE usuarios ADD COLUMN senha_hash VARCHAR(100) NULL");
        }
    }
}
