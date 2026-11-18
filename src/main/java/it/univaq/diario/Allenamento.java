package it.univaq.diario;

public record Allenamento(String tipo, int durataMinuti) {
    public Allenamento {
        if (durataMinuti <= 0) {
            throw new IllegalArgumentException("Durata non valida");
        }
    }
}
