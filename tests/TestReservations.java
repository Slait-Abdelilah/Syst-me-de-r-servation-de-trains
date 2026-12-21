import fr.train.model.*;
import fr.train.service.ReservationService;
import java.math.BigDecimal;
import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.List;

/** Tests autonomes : une erreur provoque un code de sortie non nul. */
public class TestReservations {
    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void echecAttendu(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable erreur) {
            if (type.isInstance(erreur)) return;
            throw new AssertionError("Erreur inattendue", erreur);
        }
        throw new AssertionError("Une exception " + type.getSimpleName() + " était attendue.");
    }

    public static void main(String[] arguments) throws Exception {
        Clock horloge = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);
        Train train = new Train("TGV001");
        train.ajouterWagon(new Wagon(1, ClasseVoyage.PREMIERE_CLASSE, 20));
        train.ajouterWagon(new Wagon(2, ClasseVoyage.DEUXIEME_CLASSE, 30));
        verifier(train.calculerCapacite() == 50, "Capacité incorrecte");
        Voyage voyage = new Voyage("V101", train, LocalDateTime.of(2030, 1, 2, 8, 0),
                LocalDateTime.of(2030, 1, 2, 10, 0), new BigDecimal("150"), new BigDecimal("120"));
        ReservationService service = new ReservationService(horloge, Duration.ofMinutes(15));
        Reservation premiere = service.reserver("client1", voyage, 2, 1);
        Reservation autre = service.reserver("client2", voyage, 2, 2);
        verifier(service.placesOccupees(voyage, 2).equals(List.of(1, 2)), "Plan des places occupées");
        verifier(service.placesOccupees(voyage, 1).isEmpty(), "Plan d'un wagon libre");
        echecAttendu(IllegalArgumentException.class, () -> service.placesOccupees(voyage, 99));
        echecAttendu(IllegalStateException.class, () -> service.reserver("client2", voyage, 2, 1));
        echecAttendu(IllegalStateException.class, () -> service.modifier("client1", premiere, 2, 2));
        verifier(premiere.getNumeroPlace() == 1, "La place initiale doit être conservée");
        echecAttendu(SecurityException.class, () -> service.annuler("client2", premiere));
        service.annuler("client2", autre);
        echecAttendu(IllegalStateException.class, () -> service.annuler("client2", autre));
        service.modifier("client1", premiere, 2, 2);
        verifier(premiere.getNumeroPlace() == 2, "Modification incorrecte");
        verifier(service.placesOccupees(voyage, 2).equals(List.of(2)), "Plan après annulation et modification");
        Voyage autreVoyage = new Voyage("V102", train, LocalDateTime.of(2030, 1, 3, 8, 0),
                LocalDateTime.of(2030, 1, 3, 10, 0), new BigDecimal("150"), new BigDecimal("120"));
        verifier(service.placesOccupees(autreVoyage, 2).isEmpty(), "La disponibilité dépend du voyage");

        ReservationService concurrent = new ReservationService(horloge, Duration.ofMinutes(15));
        CountDownLatch depart = new CountDownLatch(1);
        AtomicInteger succes = new AtomicInteger();
        ExecutorService executeur = Executors.newFixedThreadPool(2);
        try {
            Future<?> a = executeur.submit(() -> tenter(concurrent, voyage, depart, succes, "Abdelilah"));
            Future<?> b = executeur.submit(() -> tenter(concurrent, voyage, depart, succes, "Yassine"));
            depart.countDown();
            a.get(); b.get();
        } finally { executeur.shutdownNow(); }
        verifier(succes.get() == 1 && concurrent.getReservations().size() == 1, "Double réservation concurrente");
        System.out.println("Tests du noyau de réservation : réussis.");
    }

    private static void tenter(ReservationService service, Voyage voyage, CountDownLatch depart,
                               AtomicInteger succes, String client) {
        try {
            depart.await();
            service.reserver(client, voyage, 2, 15);
            succes.incrementAndGet();
        } catch (IllegalStateException attendu) {
            // L'autre client a obtenu la place.
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(erreur);
        }
    }
}
