package it.univaq.diario;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/allenamenti")
class AllenamentiController {
    private final ArchivioAllenamenti archivio;

    AllenamentiController(ArchivioAllenamenti archivio) {
        this.archivio = archivio;
    }

    @GetMapping
    List<Sessione> elenco() {
        return archivio.elenco();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Sessione registra(@RequestBody Richiesta richiesta) {
        Allenamento allenamento;
        try {
            allenamento = new Allenamento(richiesta.tipo(), richiesta.durataMinuti());
        } catch (IllegalArgumentException errore) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errore.getMessage(), errore);
        }
        return archivio.salva(allenamento);
    }

    record Richiesta(String tipo, int durataMinuti) {
    }
}
