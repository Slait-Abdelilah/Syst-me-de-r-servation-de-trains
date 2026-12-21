import fr.train.model.*;
import fr.train.service.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;

public final class TestStatistiques {
    public static void main(String[] args) throws Exception {
        UtilisateurService comptes = new UtilisateurService();
        Utilisateur admin = comptes.initialiserAdministrateur("Admin", "admin@example.test", "admin1234".toCharArray());
        Utilisateur client = comptes.inscrireClient("Client", "client@example.test", "client1234".toCharArray());
        Trajet trajet = new Trajet("R-T", new Gare("R", "Rabat", "Rabat", "Centre"),
                new Gare("T", "Tanger", "Tanger", "Centre"));
        Train train = new Train("T1");
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 2));
        LocalDateTime depart = LocalDateTime.of(2030, 1, 2, 8, 0);
        Voyage voyage = new Voyage("V1", trajet, train, depart, depart.plusHours(1), new BigDecimal("150"), new BigDecimal("100"));
        Voyage vide = new Voyage("V2", trajet, new Train("T2"), depart, depart.plusHours(1), BigDecimal.TEN, BigDecimal.TEN);
        Reservation premiere = new Reservation("R1", client.getIdentifiant(), voyage, 1, 1, new BigDecimal("100"), Instant.MAX);
        premiere.changerStatut(StatutReservation.CONFIRMEE);
        Reservation seconde = new Reservation("R2", client.getIdentifiant(), voyage, 1, 2, new BigDecimal("100"), Instant.MAX);
        seconde.changerStatut(StatutReservation.ANNULEE);
        Paiement accepte = new Paiement("P1", premiere, ModePaiement.ESPECES, Instant.now(), true);
        Paiement rembourse = new Paiement("P2", seconde, ModePaiement.ESPECES, Instant.now(), true);
        rembourse.rembourser();
        Paiement refuse = new Paiement("P3", seconde, ModePaiement.ESPECES, Instant.now(), false);
        StatistiqueService service = new StatistiqueService();
        List<Train> trains = List.of(train, vide.getTrain());
        List<Voyage> voyages = List.of(voyage, vide);
        List<Reservation> reservations = List.of(premiere, seconde);
        List<Paiement> paiements = List.of(accepte, rembourse, refuse);
        String rapport = service.rapport(comptes, admin, trains, voyages, reservations, paiements);
        for (String attendu : List.of("Clients : 1", "Trains : 2", "Réservations : 2", "Confirmations actuelles : 1",
                "Annulations : 1", "Encaissements : 200 MAD", "Remboursements : 100 MAD", "Recettes nettes : 100 MAD",
                "Trajet le plus réservé : R-T", "Client le plus actif : " + client.getIdentifiant(), "V1 : 50.00 %", "V2 : 0 %")) {
            if (!rapport.contains(attendu)) throw new AssertionError("Manquant : " + attendu);
        }
        try {
            service.rapport(comptes, client, trains, voyages, reservations, paiements);
            throw new AssertionError("Accès client autorisé");
        } catch (SecurityException attendu) { }
        Path dossier = Files.createTempDirectory("statistiques-");
        Path fichier = dossier.resolve("rapport.txt");
        try {
            service.exporter(comptes, admin, trains, voyages, reservations, paiements, fichier);
            if (!Files.readString(fichier).stripTrailing().equals(rapport.stripTrailing())) throw new AssertionError("Export différent");
        } finally {
            Files.deleteIfExists(fichier);
            Files.deleteIfExists(dossier);
        }
        String videRapport = service.rapport(comptes, admin, List.of(), List.of(), List.of(), List.of());
        if (!videRapport.contains("Trajet le plus réservé : Aucun") || !videRapport.contains("Client le plus actif : Aucun")) throw new AssertionError("Rapport vide");
        System.out.println("Tests des statistiques : réussis.");
    }
}
