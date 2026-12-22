import fr.train.model.*;
import fr.train.service.BilletService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;

public final class TestBillets {
    public static void main(String[] args) throws Exception {
        Train train = new Train("T1");
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 2));
        Trajet trajet = new Trajet("RT", new Gare("R", "Rabat", "Rabat", "Centre"),
                new Gare("T", "Tanger", "Tanger", "Centre"));
        LocalDateTime depart = LocalDateTime.of(2030, 1, 2, 9, 0);
        Voyage voyage = new Voyage("V1", trajet, train, depart, depart.plusHours(2),
                new BigDecimal("150"), new BigDecimal("100"));
        Reservation reservation = new Reservation("R1", "client", voyage, 1, 2, new BigDecimal("100"), Instant.MAX);
        BilletService billets = new BilletService();
        echec(IllegalStateException.class, () -> billets.afficher("client", "Client", reservation));
        reservation.changerStatut(StatutReservation.CONFIRMEE);
        echec(SecurityException.class, () -> billets.afficher("autre", "Autre", reservation));
        String texte = billets.afficher("client", "Client", reservation);
        for (String attendu : new String[] {"Billet : R1", "Voyageur : Client", "Voyage : V1", "Train : T1",
                "Rabat", "Tanger", "Wagon : 1 | Place : 2", "100 MAD", "CONFIRMEE"}) {
            if (!texte.contains(attendu)) throw new AssertionError("Billet : " + attendu);
        }
        Path dossier = Files.createTempDirectory("billet-");
        Path fichier = dossier.resolve("billet.txt");
        try {
            billets.exporter("client", "Client", reservation, fichier);
            if (!Files.readString(fichier, StandardCharsets.UTF_8).stripTrailing().equals(texte)) {
                throw new AssertionError("Export différent du billet affiché");
            }
        } finally {
            Files.deleteIfExists(fichier);
            Files.deleteIfExists(dossier);
        }
        reservation.changerStatut(StatutReservation.ANNULEE);
        echec(IllegalStateException.class, () -> billets.afficher("client", "Client", reservation));
        System.out.println("Tests des billets : réussis.");
    }

    private static void echec(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable erreur) {
            if (type.isInstance(erreur)) return;
            throw new AssertionError(erreur);
        }
        throw new AssertionError("Exception attendue : " + type.getSimpleName());
    }
}
