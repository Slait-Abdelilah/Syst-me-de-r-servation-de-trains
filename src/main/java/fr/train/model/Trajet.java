package fr.train.model;

import java.util.Objects;

/** Une liaison entre deux gares ; elle ne fixe pas de date. */
public final class Trajet {
    private final String identifiant;
    private final Gare depart;
    private final Gare arrivee;

    public Trajet(String identifiant, Gare depart, Gare arrivee) {
        if (identifiant == null || identifiant.isBlank()) throw new IllegalArgumentException("Identifiant obligatoire.");
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (depart.getIdentifiant().equals(arrivee.getIdentifiant())) {
            throw new IllegalArgumentException("Les deux gares doivent être différentes.");
        }
        this.identifiant = identifiant;
    }
    public String getIdentifiant() { return identifiant; }
    public Gare getDepart() { return depart; }
    public Gare getArrivee() { return arrivee; }
}
