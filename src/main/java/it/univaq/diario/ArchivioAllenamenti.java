package it.univaq.diario;

import java.util.List;

interface ArchivioAllenamenti {
    Sessione salva(Allenamento allenamento);

    List<Sessione> elenco();
}
