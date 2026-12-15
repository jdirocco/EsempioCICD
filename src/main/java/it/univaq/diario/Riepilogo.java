package it.univaq.diario;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

record Riepilogo(int sessioni, int minutiTotali, Map<String, Integer> minutiPerTipo) {

    static Riepilogo di(List<Sessione> elenco) {
        Map<String, Integer> perTipo = new TreeMap<>();
        int totale = 0;
        for (Sessione s : elenco) {
            perTipo.merge(s.tipo(), s.durataMinuti(), Integer::sum);
            totale += s.durataMinuti();
        }
        return new Riepilogo(elenco.size(), totale, perTipo);
    }
}
