package it.univaq.diario;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
class ArchivioInMemoria implements ArchivioAllenamenti {
    private final List<Sessione> sessioni = new ArrayList<>();

    @Override
    public synchronized Sessione salva(Allenamento allenamento) {
        var sessione = new Sessione(sessioni.size() + 1L, allenamento.tipo(), allenamento.durataMinuti());
        sessioni.add(sessione);
        return sessione;
    }

    @Override
    public synchronized List<Sessione> elenco() {
        return List.copyOf(sessioni);
    }
}
