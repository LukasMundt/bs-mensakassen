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
                // Start ++++++ kritischer Abschnitt ++++++++++++++++++++++++++++++++
                synchronized (kassen) {

                    // !!!!!!!!!!!!!! Gefahr von Deadlocks
                    for (Kasse kasse : kassen) {
                        int aktuelleWartende = kasse.getWartendeStudierende();
                        if (aktuelleWartende < minWartende) {
                            minWartende = aktuelleWartende; // warum das?
                            ausgewaehlteKasse = kasse;
                        }
                    }

                    // 2. An der ausgewählten Kasse anstellen
                    ausgewaehlteKasse.anstellen();
                }
                // Ende ++++++++++++ kritischer Abschnitt ++++++++++++++++++++++++++++
                if (!MensaSimulation.FAST)
                    System.out.println(Thread.currentThread().getName()
                        + " stellt sich an Kasse " + ausgewaehlteKasse.getId()
                        + " an. Wartende: " + ausgewaehlteKasse.getWartendeStudierende());

                // 3. Bezahlen (exklusiver Zugriff auf die Kasse)
                // Start ++++++ kritischer Abschnitt ++++++++++++++++++++++++++++++++ (gelöst in Kasse)
                ausgewaehlteKasse.bezahlen();
                // Ende ++++++++++++ kritischer Abschnitt ++++++++++++++++++++++++++++
                if (!MensaSimulation.FAST)
                    System.out.println(Thread.currentThread().getName()
                        + " hat an Kasse " + ausgewaehlteKasse.getId()
                        + " bezahlt. Zähler: " + ausgewaehlteKasse.getZaehler());

                // 4. Kasse verlassen
                // Start ++++++ kritischer Abschnitt ++++++++++++++++++++++++++++++++ (gelöst in Kasse)
                ausgewaehlteKasse.verlassen();
                // Ende ++++++++++++ kritischer Abschnitt ++++++++++++++++++++++++++++

                // 5. Essen gehen (zufällige Wartezeit)
                if (!MensaSimulation.FAST)
                    Thread.sleep(random.nextInt(1000) + 500); // 500-1500ms
                // Start ++++++++++++ kritischer Abschnitt ++++++++++++++++++++++++++++
                synchronized (mahlzeiten) {
                    for (byte[] mahlzeit : mahlzeiten) {
                        mahlzeit[1] = (byte) (mahlzeit[1] + 1);
                    }
                }
                byte[] temp = new byte[4096];
                temp[1] = 1;
                mahlzeiten.add(temp); // Race condition in der Theorie, aber hier Reihenfolge nicht relevant
                // Ende ++++++++++++ kritischer Abschnitt ++++++++++++++++++++++++++++
            }
        } catch (InterruptedException e) {
            System.out.println(Thread.currentThread().getName() + " wurde unterbrochen.");
        }
    }
}
