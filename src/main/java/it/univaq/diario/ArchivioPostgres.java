package it.univaq.diario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
@Profile("postgres")
class ArchivioPostgres implements ArchivioAllenamenti {
    private final JdbcTemplate jdbc;

    ArchivioPostgres(
        @Value("${spring.datasource.url}") String url,
        @Value("${spring.datasource.username}") String utente,
        @Value("${spring.datasource.password}") String password
    ) {
        jdbc = new JdbcTemplate(new DriverManagerDataSource(url, utente, password));
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS allenamenti (
                id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                tipo text,
                durata_minuti integer NOT NULL CHECK (durata_minuti > 0)
            )
            """);
    }

    @Override
    public Sessione salva(Allenamento allenamento) {
        return Objects.requireNonNull(jdbc.queryForObject("""
            INSERT INTO allenamenti (tipo, durata_minuti) VALUES (?, ?)
            RETURNING id, tipo, durata_minuti
            """,
            (riga, numero) -> new Sessione(
                riga.getLong("id"), riga.getString("tipo"), riga.getInt("durata_minuti")),
            allenamento.tipo(), allenamento.durataMinuti()));
    }

    @Override
    public List<Sessione> elenco() {
        return jdbc.query("""
            SELECT id, tipo, durata_minuti FROM allenamenti ORDER BY id
            """,
            (riga, numero) -> new Sessione(
                riga.getLong("id"), riga.getString("tipo"), riga.getInt("durata_minuti")));
    }
}
