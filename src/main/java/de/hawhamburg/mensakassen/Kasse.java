package de.hawhamburg.mensakassen;

import java.util.Random;

public class Kasse {
    private final int id;
    private int zaehler = 0; // Zählt die Bezahlvorgänge
    private int wartendeStudierende = 0;

    public Kasse(int id) {
        this.id = id;
    }

    public synchronized int getId() {
        return id;
    }

    // Kritischer Abschnitt ++++++++++++++++++++++++++
    public synchronized int getZaehler() {
        return zaehler;
    }

    // Kritischer Abschnitt ++++++++++++++++++++++++++
    public synchronized int getWartendeStudierende() {
        return wartendeStudierende;
    }

    // Kritischer Abschnitt ++++++++++++++++++++++++++
    // Student stellt sich an dieser Kasse an
    public synchronized void anstellen() {
        wartendeStudierende++;
    } // Race condition

    // Kritischer Abschnitt ++++++++++++++++++++++++++
    // Student verlässt die Warteschlange (nach dem Bezahlen)
    public synchronized void verlassen() {
        wartendeStudierende--; // race condition

        if (wartendeStudierende < 0) {
            throw new IllegalStateException("Anzahl wartende Studierende darf nicht kleiner 0 sein!");
        }
    }

    // Kritischer Abschnitt ++++++++++++++++++++++++++
    // Bezahlvorgang: Zähler erhöhen und zufällige Wartezeit simulieren
    public synchronized void bezahlen() throws InterruptedException {
        zaehler++; // race condition
        if (!MensaSimulation.FAST) {
            // Simuliere Bezahlvorgang (zufällige Wartezeit)
            var random = new Random();
            Thread.sleep(random.nextInt(500) + 100); // 100-600ms
        }
    }
}
