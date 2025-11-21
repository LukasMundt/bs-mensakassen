package de.hawhamburg.mensakassen;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;

class Student extends Thread {

    private final List<Kasse> kassen;
    private final Random random = new Random();
    private final List<byte[]> mahlzeiten = new LinkedList<>();

    public Student(List<Kasse> kassen) {
        this.kassen = kassen;
    }

    @Override
    public void run() {
        try {
            while (!Thread.interrupted()) {
                // 1. Kasse mit der kürzesten Warteschlange auswählen
                Kasse ausgewaehlteKasse = null;
                int minWartende = Integer.MAX_VALUE;
                for (Kasse kasse : kassen) {
                    int aktuelleWartende = kasse.getWartendeStudierende();
                    if (aktuelleWartende < minWartende) {
                        minWartende = aktuelleWartende;
                        ausgewaehlteKasse = kasse;
                    }
                }

                // 2. An der ausgewählten Kasse anstellen
                ausgewaehlteKasse.anstellen();
                if (!MensaSimulation.FAST)
                    System.out.println(Thread.currentThread().getName()
                        + " stellt sich an Kasse " + ausgewaehlteKasse.getId()
                        + " an. Wartende: " + ausgewaehlteKasse.getWartendeStudierende());

                // 3. Bezahlen (exklusiver Zugriff auf die Kasse)
                ausgewaehlteKasse.bezahlen();
                if (!MensaSimulation.FAST)
                    System.out.println(Thread.currentThread().getName()
                        + " hat an Kasse " + ausgewaehlteKasse.getId()
                        + " bezahlt. Zähler: " + ausgewaehlteKasse.getZaehler());

                // 4. Kasse verlassen
                ausgewaehlteKasse.verlassen();

                // 5. Essen gehen (zufällige Wartezeit)
                if (!MensaSimulation.FAST)
                    Thread.sleep(random.nextInt(1000) + 500); // 500-1500ms
                mahlzeiten.add(new byte[4096]);
            }
        } catch (InterruptedException e) {
            System.out.println(Thread.currentThread().getName() + " wurde unterbrochen.");
        }
    }
}
