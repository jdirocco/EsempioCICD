package it.univaq.diario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Operation(summary = "Elenca gli allenamenti")
    @GetMapping
    List<Sessione> elenco() {
        return archivio.elenco();
    }

    @Operation(summary = "Riepiloga i minuti per tipo di allenamento")
    @GetMapping("/riepilogo")
    Riepilogo riepilogo() {
        return Riepilogo.di(archivio.elenco());
    }

    @Operation(summary = "Registra un allenamento")
    @ApiResponse(responseCode = "201", description = "Allenamento registrato")
    @ApiResponse(responseCode = "400", description = "Durata non valida o richiesta malformata",
        content = @io.swagger.v3.oas.annotations.media.Content)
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

    record Richiesta(
        @Schema(example = "corsa") String tipo,
        @Schema(example = "30", minimum = "1") int durataMinuti
    ) {
    }
}
