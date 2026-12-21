package fr.train.console;

import fr.train.model.*;
import fr.train.service.*;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/** Première interface de démonstration : toutes les données sont en mémoire. */
public final class ApplicationConsole {
    private final Scanner entree;
    private final PrintStream sortie;
    private final UtilisateurService comptes = new UtilisateurService();
    private final ReseauService reseau = new ReseauService(comptes);
    private final VoyageService voyages = new VoyageService(comptes);
    private final ReservationService reservations;
    private final PaiementService paiements;
    private final BilletService billets = new BilletService();
    private Utilisateur utilisateur;

    public ApplicationConsole(InputStream entree, PrintStream sortie, Clock horloge) {
        this.entree = new Scanner(entree, java.nio.charset.StandardCharsets.UTF_8);
        this.sortie = sortie;
        reservations = new ReservationService(horloge, Duration.ofMinutes(15));
        paiements = new PaiementService(reservations, horloge);
        Utilisateur admin = comptes.initialiserAdministrateur("Administrateur", "admin@example.test", "demo1234".toCharArray());
        Gare rabat = new Gare("RAB", "Rabat Ville", "Rabat", "Centre");
        Gare tanger = new Gare("TAN", "Tanger Ville", "Tanger", "Centre");
        reseau.ajouterGare(admin, rabat);
        reseau.ajouterGare(admin, tanger);
        Trajet trajet = reseau.ajouterTrajet(admin, "RT", "RAB", "TAN");
        Train train = new Train("TGV1", TypeTrain.TGV, EtatTrain.EN_SERVICE);
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 20));
        train.ajouterWagon(new Wagon(2, ClasseVoyage.PREMIERE_CLASSE, 10));
        reseau.ajouterTrain(admin, train);
        LocalDateTime depart = LocalDateTime.now(horloge).plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        voyages.programmer(admin, new Voyage("V1", trajet, train, depart, depart.plusHours(2),
                new BigDecimal("150"), new BigDecimal("100")));
    }

    public static void main(String[] args) {
        new ApplicationConsole(System.in, System.out, Clock.systemDefaultZone()).executer();
    }

    public void executer() {
        sortie.println("Démonstration en mémoire : les données disparaissent à la fermeture.");
        try {
            while (true) {
                if (utilisateur == null) {
                    sortie.println("\n1. Voyages  2. Inscription  3. Connexion  0. Quitter");
                    String choix = lire("Choix : ");
                    if (choix.equals("0")) break;
                    essayer(() -> {
                        switch (choix) {
                            case "1" -> afficherVoyages();
                            case "2" -> inscription();
                            case "3" -> connexion();
                            default -> sortie.println("Choix invalide.");
                        }
                    });
                } else if (utilisateur.getRole() == Role.CLIENT) {
                    sortie.println("\n1. Voyages  2. Réserver  3. Mes réservations  4. Payer  5. Billet  6. Annuler  0. Déconnexion");
                    String choix = lire("Choix : ");
                    if (choix.equals("0")) { utilisateur = null; continue; }
                    essayer(() -> {
                        switch (choix) {
                            case "1" -> afficherVoyages();
                            case "2" -> reserver();
                            case "3" -> afficherReservations();
                            case "4" -> payer();
                            case "5" -> billet();
                            case "6" -> annuler();
                            default -> sortie.println("Choix invalide.");
                        }
                    });
                } else {
                    sortie.println("\n1. Voyages  2. Rapport  0. Déconnexion");
                    String choix = lire("Choix : ");
                    if (choix.equals("0")) { utilisateur = null; continue; }
                    essayer(() -> {
                        switch (choix) {
                            case "1" -> afficherVoyages();
                            case "2" -> sortie.print(new StatistiqueService().rapport(comptes, utilisateur,
                                    reseau.listerTrains(), voyages.lister(), reservations.getReservations(), paiements.lister()));
                            default -> sortie.println("Choix invalide.");
                        }
                    });
                }
            }
        } catch (FinEntree fin) {
            sortie.println("\nFin de la saisie.");
        }
        sortie.println("Au revoir.");
    }

    private void inscription() {
        String nom = lire("Nom : ");
        String email = lire("E-mail : ");
        char[] motDePasse = lire("Mot de passe : ").toCharArray();
        try { comptes.inscrireClient(nom, email, motDePasse); }
        finally { java.util.Arrays.fill(motDePasse, '\0'); }
        sortie.println("Compte créé. Connectez-vous.");
    }

    private void connexion() {
        String email = lire("E-mail : ");
        char[] motDePasse = lire("Mot de passe : ").toCharArray();
        try { utilisateur = comptes.connecter(email, motDePasse); }
        finally { java.util.Arrays.fill(motDePasse, '\0'); }
        sortie.println("Connecté : " + utilisateur.getNom());
    }

    private void afficherVoyages() {
        List<Voyage> liste = voyages.rechercher(null, null, null, null, null, null, null);
        if (liste.isEmpty()) sortie.println("Aucun voyage disponible.");
        for (Voyage v : liste) {
            sortie.println(v.getIdentifiant() + " | " + v.getTrajet().getDepart() + " → " + v.getTrajet().getArrivee()
                    + " | " + v.getDepart() + " | arrivée " + v.getArrivee());
            for (Wagon w : v.getTrain().getWagons()) sortie.println("  Wagon " + w.getNumero() + " | " + w.getClasse()
                    + " | places 1 à " + w.getCapacite() + " | " + v.prix(w.getClasse()) + " MAD");
        }
    }

    private void reserver() {
        String id = lire("Identifiant du voyage : ");
        Voyage voyage = voyages.lister().stream().filter(v -> v.getIdentifiant().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Voyage introuvable."));
        int wagon = Integer.parseInt(lire("Numéro du wagon : "));
        int place = Integer.parseInt(lire("Numéro de place : "));
        Reservation r = reservations.reserver(utilisateur.getIdentifiant(), voyage, wagon, place);
        sortie.println("Réservation créée : " + r.getReference() + " | échéance " + r.getEcheance());
    }

    private void afficherReservations() {
        reservations.expirer();
        List<Reservation> liste = reservations.getReservations().stream()
                .filter(r -> r.getClientId().equals(utilisateur.getIdentifiant())).toList();
        if (liste.isEmpty()) sortie.println("Aucune réservation.");
        for (Reservation r : liste) sortie.println(r.getReference() + " | " + r.getVoyage().getIdentifiant()
                + " | wagon " + r.getNumeroWagon() + " place " + r.getNumeroPlace() + " | " + r.getStatut());
    }

    private Reservation demanderReservation() {
        String reference = lire("Référence de réservation : ");
        return reservations.getReservations().stream().filter(r -> r.getReference().equals(reference)
                        && r.getClientId().equals(utilisateur.getIdentifiant())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable."));
    }

    private void payer() {
        Reservation reservation = demanderReservation();
        String choix = lire("Mode simulé : 1. Carte  2. Espèces  3. Portefeuille : ");
        ModePaiement mode = switch (choix) {
            case "1" -> ModePaiement.CARTE_BANCAIRE;
            case "2" -> ModePaiement.ESPECES;
            case "3" -> ModePaiement.PORTEFEUILLE_VIRTUEL;
            default -> throw new IllegalArgumentException("Mode invalide.");
        };
        paiements.payer(utilisateur.getIdentifiant(), reservation, mode, true);
        sortie.println("Paiement fictif accepté ; réservation confirmée.");
    }

    private void billet() { sortie.println(billets.afficher(utilisateur.getIdentifiant(), utilisateur.getNom(), demanderReservation())); }
    private void annuler() {
        reservations.annuler(utilisateur.getIdentifiant(), demanderReservation());
        sortie.println("Réservation annulée.");
    }
    private String lire(String invite) {
        sortie.print(invite);
        if (!entree.hasNextLine()) throw new FinEntree();
        return entree.nextLine().trim();
    }
    private void essayer(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException | IllegalStateException | SecurityException erreur) {
            sortie.println("Erreur : " + erreur.getMessage());
        }
    }
    private static final class FinEntree extends RuntimeException { }
}
