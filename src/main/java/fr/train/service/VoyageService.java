package fr.train.service;

import fr.train.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class VoyageService {
    private final List<Voyage> voyages = new ArrayList<>();
    private final UtilisateurService comptes;

    public VoyageService(UtilisateurService comptes) {
        this.comptes = java.util.Objects.requireNonNull(comptes);
    }

    public synchronized void programmer(Utilisateur administrateur, Voyage voyage) {
        comptes.verifierAdministrateur(administrateur);
        if (voyage == null || voyage.getTrajet() == null) throw new IllegalArgumentException("Trajet obligatoire.");
        if (voyage.getTrain().getEtat() != EtatTrain.EN_SERVICE) throw new IllegalArgumentException("Train indisponible.");
        for (Voyage autre : voyages) {
            if (autre.getIdentifiant().equals(voyage.getIdentifiant())) throw new IllegalArgumentException("Identifiant déjà utilisé.");
            // Deux intervalles se chevauchent si chacun commence avant la fin de l'autre.
            if (!autre.estAnnule() && autre.getTrain().getNumero().equals(voyage.getTrain().getNumero())
                    && voyage.getDepart().isBefore(autre.getArrivee()) && autre.getDepart().isBefore(voyage.getArrivee())) {
                throw new IllegalArgumentException("Ce train a déjà un voyage sur cette période.");
            }
        }
        voyages.add(voyage);
    }

    public synchronized List<Voyage> rechercher(String depart, String arrivee, LocalDate date,
                                                 ClasseVoyage classe, BigDecimal maximum, LocalTime heureMin,
                                                 Comparator<Voyage> ordre) {
        List<Voyage> resultat = new ArrayList<>();
        for (Voyage voyage : voyages) {
            if (voyage.estAnnule()) continue;
            if (depart != null && !voyage.getTrajet().getDepart().getIdentifiant().equals(depart)) continue;
            if (arrivee != null && !voyage.getTrajet().getArrivee().getIdentifiant().equals(arrivee)) continue;
            if (date != null && !voyage.getDepart().toLocalDate().equals(date)) continue;
            if (heureMin != null && voyage.getDepart().toLocalTime().isBefore(heureMin)) continue;
            if (maximum != null && (classe == null || voyage.prix(classe).compareTo(maximum) > 0)) continue;
            if (classe != null && voyage.getTrain().getWagons().stream().noneMatch(w -> w.getClasse() == classe)) continue;
            resultat.add(voyage);
        }
        if (ordre != null) resultat.sort(ordre);
        return resultat;
    }

    public synchronized List<Voyage> lister() { return List.copyOf(voyages); }

}
