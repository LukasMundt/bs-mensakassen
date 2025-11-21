package de.hawhamburg.mensakassen;

import java.util.Random;

public class Kasse {
    private final int id;
    private int zaehler = 0; // Zählt die Bezahlvorgänge
    private int wartendeStudierende = 0;

    public Kasse(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getZaehler() {
        return zaehler;
    }

    public int getWartendeStudierende() {
        return wartendeStudierende;
    }

    // Student stellt sich an dieser Kasse an
    public void anstellen() {
        wartendeStudierende++;
    }

    // Student verlässt die Warteschlange (nach dem Bezahlen)
    public void verlassen() {
        wartendeStudierende--;

        if (wartendeStudierende < 0) {
            throw new IllegalStateException("Anzahl wartende Studierende darf nicht kleiner 0 sein!");
        }
    }

    // Bezahlvorgang: Zähler erhöhen und zufällige Wartezeit simulieren
    public void bezahlen() throws InterruptedException {
        zaehler++;
        if (!MensaSimulation.FAST) {
            // Simuliere Bezahlvorgang (zufällige Wartezeit)
            var random = new Random();
            Thread.sleep(random.nextInt(500) + 100); // 100-600ms
        }
    }
}
