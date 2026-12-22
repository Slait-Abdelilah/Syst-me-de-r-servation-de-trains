package fr.train.service;

import fr.train.model.Gare;
import fr.train.model.Trajet;
import fr.train.model.Train;
import fr.train.model.Utilisateur;
import fr.train.model.Wagon;
import fr.train.model.EtatTrain;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

/** Réseau en mémoire ; les modifications sont réservées aux administrateurs actifs. */
public final class ReseauService {
    private final UtilisateurService comptes;
    private final List<Gare> gares = new ArrayList<>();
    private final List<Trajet> trajets = new ArrayList<>();
    private final List<Train> trains = new ArrayList<>();
    private final Set<String> identifiantsGaresUtilises = new HashSet<>();

    public ReseauService(UtilisateurService comptes) { this.comptes = Objects.requireNonNull(comptes); }

    public synchronized void ajouterGare(Utilisateur admin, Gare gare) {
        comptes.verifierAdministrateur(admin);
        Objects.requireNonNull(gare);
        if (!identifiantsGaresUtilises.add(gare.getIdentifiant())) throw new IllegalArgumentException("Identifiant de gare déjà utilisé.");
        gares.add(gare);
    }

    public synchronized void modifierGare(Utilisateur admin, String identifiant, String nom, String ville, String adresse) {
        comptes.verifierAdministrateur(admin);
        Gare gare = gareRequise(identifiant);
        gare.modifier(nom, ville, adresse);
    }

    public synchronized void supprimerGare(Utilisateur admin, String identifiant) {
        comptes.verifierAdministrateur(admin);
        Gare gare = gareRequise(identifiant);
        for (Trajet trajet : trajets) {
            if (trajet.getDepart() == gare || trajet.getArrivee() == gare) {
                throw new IllegalStateException("Cette gare est utilisée par un trajet.");
            }
        }
        gares.remove(gare);
    }

    public synchronized List<Gare> rechercherGares(String recherche) {
        String terme = recherche == null ? "" : recherche.trim().toLowerCase(Locale.ROOT);
        return gares.stream().filter(g -> g.getIdentifiant().toLowerCase(Locale.ROOT).contains(terme)
                || g.getNom().toLowerCase(Locale.ROOT).contains(terme)
                || g.getVille().toLowerCase(Locale.ROOT).contains(terme)).toList();
    }

    public synchronized Trajet ajouterTrajet(Utilisateur admin, String identifiant, String depart, String arrivee) {
        comptes.verifierAdministrateur(admin);
        if (trajets.stream().anyMatch(t -> t.getIdentifiant().equals(identifiant))) {
            throw new IllegalArgumentException("Identifiant de trajet déjà utilisé.");
        }
        Trajet trajet = new Trajet(identifiant, gareRequise(depart), gareRequise(arrivee));
        trajets.add(trajet);
        return trajet;
    }

    public synchronized void ajouterTrain(Utilisateur admin, Train train) {
        comptes.verifierAdministrateur(admin);
        Objects.requireNonNull(train);
        if (trains.stream().anyMatch(t -> t.getNumero().equals(train.getNumero()))) {
            throw new IllegalArgumentException("Numéro de train déjà utilisé.");
        }
        trains.add(train);
    }

    public synchronized void ajouterWagon(Utilisateur admin, String numeroTrain, Wagon wagon) {
        comptes.verifierAdministrateur(admin);
        Train train = trains.stream().filter(t -> t.getNumero().equals(numeroTrain)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Train introuvable."));
        train.ajouterWagon(wagon);
    }

    public synchronized void modifierEtatTrain(Utilisateur admin, String numeroTrain, EtatTrain etat) {
        comptes.verifierAdministrateur(admin);
        Objects.requireNonNull(etat, "État obligatoire.");
        Train train = trains.stream().filter(t -> t.getNumero().equals(numeroTrain)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Train introuvable."));
        train.setEtat(etat);
    }

    public synchronized List<Trajet> listerTrajets() { return List.copyOf(trajets); }
    public synchronized List<Train> listerTrains() { return List.copyOf(trains); }

    private Gare trouverGare(String identifiant) {
        for (Gare gare : gares) if (gare.getIdentifiant().equals(identifiant)) return gare;
        return null;
    }

    private Gare gareRequise(String identifiant) {
        Gare gare = trouverGare(identifiant);
        if (gare == null) throw new IllegalArgumentException("Gare introuvable.");
        return gare;
    }
}
