package it.univaq.diario;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AllenamentoTest {
    @Test
    void rifiutaDurataZero() {
        assertThrows(IllegalArgumentException.class, () -> new Allenamento("corsa", 0));
    }

    @Test
    void rifiutaDurataNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Allenamento("corsa", -1));
    }

    @Test
    void accettaUnMinuto() {
        assertDoesNotThrow(() -> new Allenamento("corsa", 1));
    }
}
