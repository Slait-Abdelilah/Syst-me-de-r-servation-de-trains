package fr.train.console;

import fr.train.model.*;
import fr.train.service.*;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.nio.file.Path;
import java.io.IOException;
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
                    sortie.println("\n1. Voyages  2. Inscription  3. Connexion  4. Rechercher  5. Plan des places  0. Quitter");
                    String choix = lire("Choix : ");
                    if (choix.equals("0")) break;
                    essayer(() -> {
                        switch (choix) {
                            case "1" -> afficherVoyages();
                            case "2" -> inscription();
                            case "3" -> connexion();
                            case "4" -> rechercherVoyages();
                            case "5" -> afficherPlan();
                            default -> sortie.println("Choix invalide.");
                        }
                    });
                } else if (utilisateur.getRole() == Role.CLIENT) {
                    sortie.println("\n1. Voyages  2. Réserver  3. Mes réservations  4. Payer  5. Billet  6. Annuler  7. Rechercher  8. Modifier une place  9. Exporter un billet  10. Plan des places  11. Modifier mon profil  12. Modifier mon mot de passe  13. Rejoindre la liste d'attente  14. Mes paiements  15. Rembourser un paiement  16. Mes listes d'attente  17. Quitter une liste d'attente  0. Déconnexion");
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
                            case "7" -> rechercherVoyages();
                            case "8" -> modifierReservation();
                            case "9" -> exporterBillet();
                            case "10" -> afficherPlan();
                            case "11" -> modifierProfil();
                            case "12" -> modifierMotDePasse();
                            case "13" -> rejoindreAttente();
                            case "14" -> afficherPaiements();
                            case "15" -> rembourserPaiement();
                            case "16" -> afficherAttentes();
                            case "17" -> quitterAttente();
                            default -> sortie.println("Choix invalide.");
                        }
                    });
                } else {
                    sortie.println("\n1. Voyages  2. Rapport  3. Gares  4. Ajouter une gare  5. Modifier une gare  6. Supprimer une gare  7. Trajets  8. Ajouter un trajet  9. Trains  10. Ajouter un train  11. Programmer un voyage  12. Exporter le rapport  13. Comptes  14. Désactiver un compte  15. Ajouter un wagon  16. Modifier l'état d'un train  0. Déconnexion");
                    String choix = lire("Choix : ");
                    if (choix.equals("0")) { utilisateur = null; continue; }
                    essayer(() -> {
                        switch (choix) {
                            case "1" -> afficherVoyages();
                            case "2" -> sortie.print(new StatistiqueService().rapport(comptes, utilisateur,
                                    reseau.listerTrains(), voyages.lister(), reservations.getReservations(), paiements.lister()));
                            case "3" -> listerGares();
                            case "4" -> ajouterGare();
                            case "5" -> modifierGare();
                            case "6" -> supprimerGare();
                            case "7" -> listerTrajets();
                            case "8" -> ajouterTrajet();
                            case "9" -> listerTrains();
                            case "10" -> ajouterTrain();
                            case "11" -> programmerVoyage();
                            case "12" -> exporterRapport();
                            case "13" -> listerComptes();
                            case "14" -> desactiverCompte();
                            case "15" -> ajouterWagon();
                            case "16" -> modifierEtatTrain();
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

    private void listerComptes() {
        comptes.verifierAdministrateur(utilisateur);
        for (Utilisateur compte : comptes.lister()) {
            sortie.println(compte.getEmail() + " | " + compte.getNom() + " | " + compte.getRole()
                    + " | " + (compte.estActif() ? "ACTIF" : "DÉSACTIVÉ"));
        }
    }

    private void desactiverCompte() {
        String email = lire("E-mail du compte : ");
        Utilisateur cible = comptes.lister().stream().filter(c -> c.getEmail().equalsIgnoreCase(email))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
        comptes.desactiver(utilisateur, cible);
        sortie.println("Compte désactivé.");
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

    private void rechercherVoyages() {
        String depart = facultatif(lire("Gare de départ (identifiant, vide pour toutes) : "));
        String arrivee = facultatif(lire("Gare d'arrivée (identifiant, vide pour toutes) : "));
        String texteDate = lire("Date (AAAA-MM-JJ, vide pour toutes) : ");
        LocalDate date = texteDate.isEmpty() ? null : LocalDate.parse(texteDate);
        String choixClasse = lire("Classe (1 : première, 2 : deuxième, vide : toutes) : ");
        ClasseVoyage classe = switch (choixClasse) {
            case "" -> null;
            case "1" -> ClasseVoyage.PREMIERE_CLASSE;
            case "2" -> ClasseVoyage.DEUXIEME_CLASSE;
            default -> throw new IllegalArgumentException("Classe invalide.");
        };
        String textePrix = lire("Prix maximum en MAD (vide : sans limite) : ");
        BigDecimal maximum = textePrix.isEmpty() ? null : new BigDecimal(textePrix);
        if (maximum != null && (maximum.signum() < 0 || classe == null)) {
            throw new IllegalArgumentException("Prix positif ou nul et classe obligatoires pour filtrer par prix.");
        }
        String texteHeure = lire("Heure de départ minimale (HH:MM, vide : sans limite) : ");
        LocalTime heure = texteHeure.isEmpty() ? null : LocalTime.parse(texteHeure);
        String tri = lire("Tri (1 : départ, 2 : durée, 3 : prix) : ");
        Comparator<Voyage> ordre = switch (tri) {
            case "", "1" -> Comparator.comparing(Voyage::getDepart);
            case "2" -> Comparator.comparing(Voyage::getDuree).thenComparing(Voyage::getDepart);
            case "3" -> {
                if (classe == null) throw new IllegalArgumentException("Choisissez une classe pour trier par prix.");
                yield Comparator.comparing((Voyage v) -> v.prix(classe)).thenComparing(Voyage::getDepart);
            }
            default -> throw new IllegalArgumentException("Tri invalide.");
        };
        List<Voyage> resultat = voyages.rechercher(depart, arrivee, date, classe, maximum, heure, ordre);
        if (resultat.isEmpty()) { sortie.println("Aucun voyage ne correspond à votre recherche."); return; }
        sortie.println("Identifiant | Départ | Arrivée | Horaire départ | Horaire arrivée | Prix MAD");
        for (Voyage v : resultat) {
            String prix = classe == null ? "1re " + v.prix(ClasseVoyage.PREMIERE_CLASSE) + " / 2e "
                    + v.prix(ClasseVoyage.DEUXIEME_CLASSE) : v.prix(classe).toString();
            sortie.println(v.getIdentifiant() + " | " + v.getTrajet().getDepart() + " | " + v.getTrajet().getArrivee()
                    + " | " + v.getDepart() + " | " + v.getArrivee() + " | " + prix);
        }
    }

    private String facultatif(String valeur) { return valeur.isEmpty() ? null : valeur; }

    private void listerGares() {
        List<Gare> gares = reseau.rechercherGares(lire("Recherche par identifiant, nom ou ville (vide : toutes) : "));
        if (gares.isEmpty()) sortie.println("Aucune gare trouvée.");
        for (Gare gare : gares) sortie.println(gare.getIdentifiant() + " | " + gare.getNom() + " | " + gare.getVille() + " | " + gare.getAdresse());
    }

    private void ajouterGare() {
        String id = lire("Identifiant : ");
        String nom = lire("Nom : ");
        String ville = lire("Ville : ");
        String adresse = lire("Adresse : ");
        reseau.ajouterGare(utilisateur, new Gare(id, nom, ville, adresse));
        sortie.println("Gare ajoutée.");
    }

    private void modifierGare() {
        String id = lire("Identifiant : ");
        String nom = lire("Nouveau nom : ");
        String ville = lire("Nouvelle ville : ");
        String adresse = lire("Nouvelle adresse : ");
        reseau.modifierGare(utilisateur, id, nom, ville, adresse);
        sortie.println("Gare modifiée.");
    }

    private void supprimerGare() {
        reseau.supprimerGare(utilisateur, lire("Identifiant : "));
        sortie.println("Gare supprimée.");
    }

    private void listerTrajets() {
        if (reseau.listerTrajets().isEmpty()) sortie.println("Aucun trajet.");
        for (Trajet trajet : reseau.listerTrajets()) sortie.println(trajet.getIdentifiant() + " | " + trajet.getDepart() + " → " + trajet.getArrivee());
    }

    private void ajouterTrajet() {
        String id = lire("Identifiant du trajet : ");
        String depart = lire("Identifiant de la gare de départ : ");
        String arrivee = lire("Identifiant de la gare d'arrivée : ");
        reseau.ajouterTrajet(utilisateur, id, depart, arrivee);
        sortie.println("Trajet ajouté.");
    }

    private void listerTrains() {
        if (reseau.listerTrains().isEmpty()) sortie.println("Aucun train.");
        for (Train train : reseau.listerTrains()) sortie.println(train.getNumero() + " | " + train.getType() + " | " + train.getEtat() + " | " + train.calculerCapacite() + " places");
    }

    private void modifierEtatTrain() {
        String numero = lire("Numéro du train : ");
        EtatTrain etat = switch (lire("État (1 : en service, 2 : maintenance, 3 : hors service) : ")) {
            case "1" -> EtatTrain.EN_SERVICE;
            case "2" -> EtatTrain.EN_MAINTENANCE;
            case "3" -> EtatTrain.HORS_SERVICE;
            default -> throw new IllegalArgumentException("État invalide.");
        };
        reseau.modifierEtatTrain(utilisateur, numero, etat);
        sortie.println("État du train modifié.");
    }

    private void ajouterWagon() {
        String train = lire("Numéro du train : ");
        int numero = Integer.parseInt(lire("Numéro du wagon : "));
        ClasseVoyage classe = switch (lire("Classe (1 : première, 2 : deuxième) : ")) {
            case "1" -> ClasseVoyage.PREMIERE_CLASSE;
            case "2" -> ClasseVoyage.DEUXIEME_CLASSE;
            default -> throw new IllegalArgumentException("Classe invalide.");
        };
        int capacite = Integer.parseInt(lire("Nombre de places : "));
        reseau.ajouterWagon(utilisateur, train, new Wagon(numero, classe, capacite));
        sortie.println("Wagon ajouté.");
    }

    private void ajouterTrain() {
        String numero = lire("Numéro du train : ");
        TypeTrain type = switch (lire("Type (1 : TGV, 2 : Intervilles, 3 : régional) : ")) {
            case "1" -> TypeTrain.TGV;
            case "2" -> TypeTrain.INTERVILLES;
            case "3" -> TypeTrain.REGIONAL;
            default -> throw new IllegalArgumentException("Type invalide.");
        };
        int capacite = Integer.parseInt(lire("Nombre de places du wagon de deuxième classe : "));
        Train train = new Train(numero, type, EtatTrain.EN_SERVICE);
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, capacite));
        reseau.ajouterTrain(utilisateur, train);
        sortie.println("Train ajouté.");
    }

    private void programmerVoyage() {
        String id = lire("Identifiant du voyage : ");
        String idTrajet = lire("Identifiant du trajet : ");
        Trajet trajet = reseau.listerTrajets().stream().filter(t -> t.getIdentifiant().equals(idTrajet)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Trajet introuvable."));
        String numeroTrain = lire("Numéro du train : ");
        Train train = reseau.listerTrains().stream().filter(t -> t.getNumero().equals(numeroTrain)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Train introuvable."));
        LocalDateTime depart = LocalDateTime.parse(lire("Départ (AAAA-MM-JJTHH:MM) : "));
        LocalDateTime arrivee = LocalDateTime.parse(lire("Arrivée (AAAA-MM-JJTHH:MM) : "));
        BigDecimal prixPremiere = new BigDecimal(lire("Prix première classe : "));
        BigDecimal prixDeuxieme = new BigDecimal(lire("Prix deuxième classe : "));
        voyages.programmer(utilisateur, new Voyage(id, trajet, train, depart, arrivee, prixPremiere, prixDeuxieme));
        sortie.println("Voyage programmé.");
    }

    private Voyage demanderVoyage() {
        String id = lire("Identifiant du voyage : ");
        return voyages.lister().stream().filter(v -> v.getIdentifiant().equals(id) && !v.estAnnule()).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Voyage introuvable."));
    }

    private void afficherPlan() {
        Voyage voyage = demanderVoyage();
        for (Wagon wagon : voyage.getTrain().getWagons()) {
            List<Integer> occupees = reservations.placesOccupees(voyage, wagon.getNumero());
            sortie.println("Wagon " + wagon.getNumero() + " | " + wagon.getClasse());
            for (int place = 1; place <= wagon.getCapacite(); place++) {
                sortie.println("Place " + place + " : " + (occupees.contains(place) ? "occupée" : "libre"));
            }
        }
    }

    private void modifierProfil() {
        String nom = lire("Nouveau nom : ");
        String email = lire("Nouvel e-mail : ");
        comptes.modifierProfil(utilisateur, nom, email);
        sortie.println("Profil modifié.");
    }

    private void modifierMotDePasse() {
        char[] ancien = lire("Ancien mot de passe : ").toCharArray();
        char[] nouveau = null;
        try {
            nouveau = lire("Nouveau mot de passe : ").toCharArray();
            comptes.modifierMotDePasse(utilisateur, ancien, nouveau);
        } finally {
            java.util.Arrays.fill(ancien, '\0');
            if (nouveau != null) java.util.Arrays.fill(nouveau, '\0');
        }
        sortie.println("Mot de passe modifié.");
    }

    private void rejoindreAttente() {
        Voyage voyage = demanderVoyage();
        reservations.rejoindreAttente(utilisateur.getIdentifiant(), voyage, lireClasse());
        sortie.println("Inscription sur la liste d'attente effectuée.");
    }

    private ClasseVoyage lireClasse() {
        return switch (lire("Classe (1 : première, 2 : deuxième) : ")) {
            case "1" -> ClasseVoyage.PREMIERE_CLASSE;
            case "2" -> ClasseVoyage.DEUXIEME_CLASSE;
            default -> throw new IllegalArgumentException("Classe invalide.");
        };
    }

    private void afficherAttentes() {
        List<ReservationService.InscriptionAttente> inscriptions = reservations.inscriptionsAttente(utilisateur.getIdentifiant());
        if (inscriptions.isEmpty()) sortie.println("Aucune inscription en liste d'attente.");
        for (ReservationService.InscriptionAttente inscription : inscriptions) {
            sortie.println("Voyage " + inscription.voyageId() + " | " + inscription.classe());
        }
    }

    private void quitterAttente() {
        String voyageId = lire("Identifiant du voyage : ");
        reservations.quitterAttente(utilisateur.getIdentifiant(), voyageId, lireClasse());
        sortie.println("Inscription en liste d'attente supprimée.");
    }

    private void reserver() {
        Voyage voyage = demanderVoyage();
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
                + " | wagon " + r.getNumeroWagon() + " place " + r.getNumeroPlace() + " | " + r.getStatut()
                + " | " + r.getPrix() + " MAD" + (r.getStatut() == StatutReservation.EN_ATTENTE
                ? " | échéance " + r.getEcheance() : ""));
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
        boolean accepte = switch (lire("Résultat simulé (1 : accepté, 2 : refusé) : ")) {
            case "1" -> true;
            case "2" -> false;
            default -> throw new IllegalArgumentException("Résultat invalide.");
        };
        Paiement paiement = paiements.payer(utilisateur.getIdentifiant(), reservation, mode, accepte);
        sortie.println("Paiement fictif " + (accepte ? "accepté ; réservation confirmée." : "refusé ; réservation toujours en attente.")
                + " Référence : " + paiement.getReference());
    }

    private void afficherPaiements() {
        List<Paiement> liste = paiements.lister().stream()
                .filter(p -> p.getReservation().getClientId().equals(utilisateur.getIdentifiant())).toList();
        if (liste.isEmpty()) sortie.println("Aucun paiement.");
        for (Paiement paiement : liste) sortie.println(paiement.getReference() + " | réservation "
                + paiement.getReservation().getReference() + " | " + paiement.getMode() + " | "
                + paiement.getMontant() + " MAD | " + paiement.getStatut());
    }

    private void rembourserPaiement() {
        String reference = lire("Référence du paiement : ");
        Paiement paiement = paiements.lister().stream().filter(p -> p.getReference().equals(reference)
                && p.getReservation().getClientId().equals(utilisateur.getIdentifiant())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Paiement introuvable."));
        paiements.rembourser(utilisateur.getIdentifiant(), paiement);
        sortie.println("Remboursement fictif effectué. La réservation reste inchangée.");
    }

    private void billet() { sortie.println(billets.afficher(utilisateur.getIdentifiant(), utilisateur.getNom(), demanderReservation())); }
    private void modifierReservation() {
        Reservation reservation = demanderReservation();
        int wagon = Integer.parseInt(lire("Nouveau numéro de wagon : "));
        int place = Integer.parseInt(lire("Nouveau numéro de place : "));
        reservations.modifier(utilisateur.getIdentifiant(), reservation, wagon, place);
        sortie.println("Place modifiée.");
    }
    private void exporterRapport() {
        String nomFichier = lire("Chemin du fichier TXT : ");
        if (nomFichier.isBlank()) throw new IllegalArgumentException("Chemin obligatoire.");
        try {
            new StatistiqueService().exporter(comptes, utilisateur, reseau.listerTrains(), voyages.lister(),
                    reservations.getReservations(), paiements.lister(), Path.of(nomFichier));
        } catch (IOException erreur) {
            sortie.println("Erreur d'export : " + erreur.getMessage());
            return;
        }
        sortie.println("Rapport exporté.");
    }
    private void exporterBillet() {
        Reservation reservation = demanderReservation();
        String nomFichier = lire("Chemin du fichier TXT : ");
        if (nomFichier.isBlank()) throw new IllegalArgumentException("Chemin obligatoire.");
        try {
            billets.exporter(utilisateur.getIdentifiant(), utilisateur.getNom(), reservation, Path.of(nomFichier));
        } catch (IOException erreur) {
            sortie.println("Erreur d'export : " + erreur.getMessage());
            return;
        }
        sortie.println("Billet exporté.");
    }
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
        catch (IllegalArgumentException | IllegalStateException | SecurityException | java.time.DateTimeException erreur) {
            sortie.println("Erreur : " + erreur.getMessage());
        }
    }
    private static final class FinEntree extends RuntimeException { }
}
