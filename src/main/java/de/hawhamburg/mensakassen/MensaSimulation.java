package de.hawhamburg.mensakassen;

import java.util.ArrayList;
import java.util.List;

public class MensaSimulation {

    public static final boolean FAST = false;

    private static int ANZAHL_KASSEN = 3;
    private static int ANZAHL_STUDENTEN = 10;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("MENSAKASSEN SIMULATION");

        // --- Parameter einlesen ---
        if (args.length >= 1) {
            ANZAHL_STUDENTEN = Integer.parseInt(args[0]);
        }
        if (args.length >= 2) {
            ANZAHL_KASSEN = Integer.parseInt(args[1]);
        }

        System.out.println("Starte Simulation mit "
                + ANZAHL_STUDENTEN + " Studenten und "
                + ANZAHL_KASSEN + " Kassen.");

        // Kassen erstellen
        List<Kasse> kassen = new ArrayList<>();
        for (int i = 0; i < ANZAHL_KASSEN; i++) {
            kassen.add(new Kasse(i + 1));
        }

        // Studierende erstellen und starten
        List<Student> studierende = new ArrayList<>();
        for (int i = 0; i < ANZAHL_STUDENTEN; i++) {
            Student student = new Student(kassen);
            student.setName("Student-" + (i + 1));
            studierende.add(student);
            student.start();
        }

        // Simulation nach XX Sekunden beenden
        Thread.sleep(20000);
        for (Student student : studierende) {
            student.interrupt();
        }

        // Auf Beendigung der Studierenden warten
        for (Student student : studierende) {
            student.join();
        }

        // Ergebnisse ausgeben
        System.out.println("\n--- Simulation beendet ---");
        for (Kasse kasse : kassen) {
            System.out.println("Kasse " + kasse.getId()
                    + ": " + kasse.getZaehler() + " Bezahlvorgänge");
        }
    }
}
