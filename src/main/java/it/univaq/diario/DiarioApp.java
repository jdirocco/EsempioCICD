package it.univaq.diario;

public class DiarioApp {
    public static void main(String[] args) {
        Allenamento sessione = new Allenamento("corsa", 30);
        System.out.println(sessione.tipo() + ": " + sessione.durataMinuti() + " minuti");
    }
}
