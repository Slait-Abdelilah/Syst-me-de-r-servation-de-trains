package fr.train.model;

import java.math.BigDecimal;
import java.time.Instant;

/** Une réservation conserve son prix et son échéance au moment de sa création. */
public final class Reservation {
    private final String reference;
    private final String clientId;
    private final Voyage voyage;
    private final Instant echeance;
    private int numeroWagon;
    private int numeroPlace;
    private BigDecimal prix;
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    public Reservation(String reference, String clientId, Voyage voyage, int numeroWagon,
                       int numeroPlace, BigDecimal prix, Instant echeance) {
        this.reference = reference;
        this.clientId = clientId;
        this.voyage = voyage;
        this.numeroWagon = numeroWagon;
        this.numeroPlace = numeroPlace;
        this.prix = prix;
        this.echeance = echeance;
    }

    public String getReference() { return reference; }
    public String getClientId() { return clientId; }
    public Voyage getVoyage() { return voyage; }
    public int getNumeroWagon() { return numeroWagon; }
    public int getNumeroPlace() { return numeroPlace; }
    public BigDecimal getPrix() { return prix; }
    public Instant getEcheance() { return echeance; }
    public StatutReservation getStatut() { return statut; }
    public boolean estActive() { return statut == StatutReservation.EN_ATTENTE || statut == StatutReservation.CONFIRMEE; }
    public void changerPlace(int wagon, int place, BigDecimal nouveauPrix) {
        numeroWagon = wagon;
        numeroPlace = place;
        prix = nouveauPrix;
    }
    public void changerStatut(StatutReservation nouveauStatut) { statut = nouveauStatut; }
}
