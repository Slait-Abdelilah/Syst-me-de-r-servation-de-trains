package fr.train.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Voyage {
    private final String identifiant;
    private final Train train;
    private final Trajet trajet;
    private final LocalDateTime depart;
    private final LocalDateTime arrivee;
    private final BigDecimal prixPremiere;
    private final BigDecimal prixDeuxieme;
    private boolean annule;

    public Voyage(String identifiant, Train train, LocalDateTime depart, LocalDateTime arrivee,
                  BigDecimal prixPremiere, BigDecimal prixDeuxieme) {
        this(identifiant, null, train, depart, arrivee, prixPremiere, prixDeuxieme);
    }

    public Voyage(String identifiant, Trajet trajet, Train train, LocalDateTime depart, LocalDateTime arrivee,
                  BigDecimal prixPremiere, BigDecimal prixDeuxieme) {
        if (identifiant == null || identifiant.isBlank()) throw new IllegalArgumentException("Identifiant obligatoire.");
        this.train = Objects.requireNonNull(train);
        this.trajet = trajet;
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (!arrivee.isAfter(depart)) throw new IllegalArgumentException("L'arrivée doit suivre le départ.");
        if (prixPremiere == null || prixDeuxieme == null || prixPremiere.signum() <= 0 || prixDeuxieme.signum() <= 0) {
            throw new IllegalArgumentException("Les prix doivent être positifs.");
        }
        this.identifiant = identifiant;
        this.prixPremiere = prixPremiere;
        this.prixDeuxieme = prixDeuxieme;
    }

    public String getIdentifiant() { return identifiant; }
    public Train getTrain() { return train; }
    public Trajet getTrajet() { return trajet; }
    public LocalDateTime getDepart() { return depart; }
    public LocalDateTime getArrivee() { return arrivee; }
    public Duration getDuree() { return Duration.between(depart, arrivee); }
    public boolean estAnnule() { return annule; }
    public void annuler() { annule = true; }
    public BigDecimal prix(ClasseVoyage classe) {
        return Objects.requireNonNull(classe) == ClasseVoyage.PREMIERE_CLASSE ? prixPremiere : prixDeuxieme;
    }
}
