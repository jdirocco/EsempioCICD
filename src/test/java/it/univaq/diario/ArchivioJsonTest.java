package it.univaq.diario;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ArchivioJsonTest {
    @Test
    void recuperaSessioniDopoLaRiapertura(@TempDir Path directory) {
        String file = directory.resolve("diario.json").toString();
        var mapper = new ObjectMapper();
        var prima = new ArchivioJson(mapper, file).salva(new Allenamento("corsa", 30));
        var riaperto = new ArchivioJson(mapper, file);
        assertEquals(List.of(prima), riaperto.elenco());
        assertEquals(2L, riaperto.salva(new Allenamento("nuoto", 45)).id());
    }
}
