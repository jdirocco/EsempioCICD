package it.univaq.diario;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiepilogoTest {
    @Test
    void sommaIMinutiPerTipo() {
        var riepilogo = Riepilogo.di(List.of(
            new Sessione(1, "corsa", 30),
            new Sessione(2, "nuoto", 45),
            new Sessione(3, "corsa", 20)));

        assertEquals(3, riepilogo.sessioni());
        assertEquals(95, riepilogo.minutiTotali());
        assertEquals(Map.of("corsa", 50, "nuoto", 45), riepilogo.minutiPerTipo());
    }

    @Test
    void diarioVuoto() {
        var riepilogo = Riepilogo.di(List.of());

        assertEquals(0, riepilogo.sessioni());
        assertEquals(0, riepilogo.minutiTotali());
    }
}
