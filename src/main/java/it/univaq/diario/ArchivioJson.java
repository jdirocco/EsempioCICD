package it.univaq.diario;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;

@org.springframework.context.annotation.Profile("!postgres")
@Repository
class ArchivioJson implements ArchivioAllenamenti {
    private final Path file;
    private final ObjectMapper mapper;

    ArchivioJson(ObjectMapper mapper, @Value("${diario.file:./dati/allenamenti.json}") String percorso) {
        this.mapper = mapper;
        this.file = Path.of(percorso).toAbsolutePath();
    }

    public synchronized List<Sessione> elenco() {
        if (Files.notExists(file)) return List.of();
        try {
            return mapper.readValue(file.toFile(), new TypeReference<List<Sessione>>() {});
        } catch (IOException e) {
            throw new UncheckedIOException("Lettura del diario fallita", e);
        }
    }

    public synchronized Sessione salva(Allenamento allenamento) {
        var sessioni = new ArrayList<>(elenco());
        long id = sessioni.stream().mapToLong(Sessione::id).max().orElse(0) + 1;
        var nuova = new Sessione(id, allenamento.tipo(), allenamento.durataMinuti());
        sessioni.add(nuova);
        try {
            Files.createDirectories(file.getParent());
            Path tmp = Files.createTempFile(file.getParent(), "diario-", ".tmp");
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), sessioni);
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Scrittura del diario fallita", e);
        }
        return nuova;
    }
}
