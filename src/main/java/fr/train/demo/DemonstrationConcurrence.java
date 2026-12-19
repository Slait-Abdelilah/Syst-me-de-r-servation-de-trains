package fr.train.demo;

import fr.train.model.*;
import fr.train.service.ReservationService;
import java.math.BigDecimal;
import java.time.*;
import java.util.concurrent.*;

/** Démonstration autonome : java -cp out fr.train.demo.DemonstrationConcurrence. */
public final class DemonstrationConcurrence {
    private DemonstrationConcurrence() { }

    public static void main(String[] args) throws InterruptedException {
        Train train = new Train("TGV001");
        train.ajouterWagon(new Wagon(2, ClasseVoyage.DEUXIEME_CLASSE, 30));
        LocalDateTime depart = LocalDateTime.now().plusDays(1);
        Voyage voyage = new Voyage("V101", train, depart, depart.plusHours(2),
                new BigDecimal("150"), new BigDecimal("120"));
        ReservationService service = new ReservationService(Clock.systemDefaultZone(), Duration.ofMinutes(15));
        CountDownLatch departCommun = new CountDownLatch(1);
        Runnable client1 = demande(service, voyage, departCommun, "Abdelilah");
        Runnable client2 = demande(service, voyage, departCommun, "Yassine");

        System.out.println("Démonstration avec Thread et Runnable :");
        Thread premier = new Thread(client1);
        Thread second = new Thread(client2);
        premier.start();
        second.start();
        departCommun.countDown();
        premier.join();
        second.join();

        System.out.println("\nDémonstration avec ExecutorService sur un autre voyage :");
        Voyage autre = new Voyage("V102", train, depart.plusDays(1), depart.plusDays(1).plusHours(2),
                new BigDecimal("150"), new BigDecimal("120"));
        CountDownLatch signal = new CountDownLatch(1);
        ExecutorService executeur = Executors.newFixedThreadPool(2);
        try {
            Future<?> tache1 = executeur.submit(demande(service, autre, signal, "Abdelilah"));
            Future<?> tache2 = executeur.submit(demande(service, autre, signal, "Yassine"));
            signal.countDown();
            try { tache1.get(); tache2.get(); }
            catch (ExecutionException erreur) { throw new IllegalStateException("Échec de la démonstration", erreur); }
        } finally {
            executeur.shutdown();
        }
    }

    private static Runnable demande(ReservationService service, Voyage voyage, CountDownLatch depart, String client) {
        return () -> {
            try {
                depart.await();
                Reservation reservation = service.reserver(client, voyage, 2, 15);
                System.out.println(client + " obtient la place : " + reservation.getReference());
            } catch (IllegalStateException erreur) {
                System.out.println(client + " : " + erreur.getMessage());
            } catch (InterruptedException erreur) {
                Thread.currentThread().interrupt();
                System.out.println(client + " : demande interrompue.");
            }
        };
    }
}
