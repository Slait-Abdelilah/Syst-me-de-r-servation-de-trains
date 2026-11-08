import fr.train.model.*;
import fr.train.service.ReservationService;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public final class TestAttente {
    public static void main(String[] args) {
        Clock horloge = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);
        Train train = new Train("T");
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 1));
        Voyage voyage = new Voyage("V", train, LocalDateTime.of(2030, 1, 2, 8, 0),
                LocalDateTime.of(2030, 1, 2, 9, 0), new BigDecimal("150"), new BigDecimal("100"));
        ReservationService service = new ReservationService(horloge, Duration.ofMinutes(15));
        Reservation premiere = service.reserver("premier", voyage, 1, 1);
        service.rejoindreAttente("suivant", voyage, ClasseVoyage.DEUXIEME_CLASSE);
        service.rejoindreAttente("dernier", voyage, ClasseVoyage.DEUXIEME_CLASSE);
        try {
            service.rejoindreAttente("suivant", voyage, ClasseVoyage.DEUXIEME_CLASSE);
            throw new AssertionError("Inscription multiple acceptée");
        } catch (IllegalArgumentException attendu) { }
        service.annuler("premier", premiere);
        Reservation suivante = service.getReservations().get(1);
        if (!suivante.getClientId().equals("suivant") || suivante.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new AssertionError("Ordre FIFO incorrect");
        }
        service.annuler("suivant", suivante);
        if (!service.getReservations().get(2).getClientId().equals("dernier")) throw new AssertionError("Second client");
        ReservationService retrait = new ReservationService(horloge, Duration.ofMinutes(15));
        Reservation initiale = retrait.reserver("titulaire", voyage, 1, 1);
        retrait.rejoindreAttente("alice", voyage, ClasseVoyage.DEUXIEME_CLASSE);
        retrait.rejoindreAttente("bob", voyage, ClasseVoyage.DEUXIEME_CLASSE);
        retrait.rejoindreAttente("chloe", voyage, ClasseVoyage.DEUXIEME_CLASSE);
        if (!retrait.inscriptionsAttente("bob").equals(List.of(new ReservationService.InscriptionAttente("V", ClasseVoyage.DEUXIEME_CLASSE)))) throw new AssertionError("Liste personnelle");
        if (!retrait.inscriptionsAttente("autre").isEmpty()) throw new AssertionError("Inscriptions d'autrui visibles");
        try {
            retrait.quitterAttente("autre", "V", ClasseVoyage.DEUXIEME_CLASSE);
            throw new AssertionError("Retrait d'une inscription absente accepté");
        } catch (IllegalArgumentException attendu) { }
        retrait.quitterAttente("bob", "V", ClasseVoyage.DEUXIEME_CLASSE);
        if (!retrait.inscriptionsAttente("bob").isEmpty()) throw new AssertionError("Inscription encore présente");
        retrait.annuler("titulaire", initiale);
        Reservation attribuee = retrait.getReservations().get(1);
        if (!attribuee.getClientId().equals("alice") || !retrait.inscriptionsAttente("alice").isEmpty()) throw new AssertionError("Ordre après retrait");
        retrait.annuler("alice", attribuee);
        if (!retrait.getReservations().get(2).getClientId().equals("chloe")) throw new AssertionError("Ordre des inscriptions restantes");
        try {
            retrait.quitterAttente("bob", "V", ClasseVoyage.DEUXIEME_CLASSE);
            throw new AssertionError("Second retrait accepté");
        } catch (IllegalArgumentException attendu) { }
        System.out.println("Tests de la liste d'attente : réussis.");
    }
}
