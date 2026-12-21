import fr.train.model.*;
import fr.train.service.*;
import java.math.BigDecimal;
import java.time.*;

public final class TestPaiements {
    public static void main(String[] args) {
        Clock horloge = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);
        Train train = new Train("T1");
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 2));
        train.ajouterWagon(new Wagon(2, ClasseVoyage.PREMIERE_CLASSE, 1));
        Voyage voyage = new Voyage("V1", train, LocalDateTime.of(2030, 1, 2, 8, 0),
                LocalDateTime.of(2030, 1, 2, 9, 0), new BigDecimal("150"), new BigDecimal("120"));
        ReservationService reservations = new ReservationService(horloge, Duration.ofMinutes(15));
        PaiementService paiements = new PaiementService(reservations, horloge);
        Reservation reservation = reservations.reserver("client", voyage, 1, 1);
        Paiement refuse = paiements.payer("client", reservation, ModePaiement.CARTE_BANCAIRE, false);
        if (refuse.getStatut() != StatutPaiement.REFUSE || reservation.getStatut() != StatutReservation.EN_ATTENTE) throw new AssertionError("Paiement refusé");
        Paiement accepte = paiements.payer("client", reservation, ModePaiement.ESPECES, true);
        if (reservation.getStatut() != StatutReservation.CONFIRMEE) throw new AssertionError("Confirmation");
        echec(IllegalStateException.class, () -> reservations.modifier("client", reservation, 2, 1));
        if (reservation.getNumeroWagon() != 1 || reservation.getPrix().compareTo(accepte.getMontant()) != 0) throw new AssertionError("Tarif payé modifié");
        reservations.modifier("client", reservation, 1, 2);
        if (reservation.getNumeroPlace() != 2) throw new AssertionError("Changement de place au même tarif");
        echec(IllegalStateException.class, () -> paiements.payer("client", reservation, ModePaiement.ESPECES, true));
        echec(SecurityException.class, () -> paiements.rembourser("autre", accepte));
        paiements.rembourser("client", accepte);
        echec(IllegalStateException.class, () -> paiements.rembourser("client", accepte));
        if (accepte.getStatut() != StatutPaiement.REMBOURSE) throw new AssertionError("Remboursement");
        System.out.println("Tests des paiements : réussis.");
    }

    private static void echec(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError(e);
        }
        throw new AssertionError("Exception attendue : " + type.getSimpleName());
    }
}
