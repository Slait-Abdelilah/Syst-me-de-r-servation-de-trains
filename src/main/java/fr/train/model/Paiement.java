package fr.train.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public final class Paiement {
    private final String reference;
    private final Reservation reservation;
    private final ModePaiement mode;
    private final BigDecimal montant;
    private final Instant date;
    private StatutPaiement statut;

    public Paiement(String reference, Reservation reservation, ModePaiement mode, Instant date, boolean accepte) {
        this.reference = Objects.requireNonNull(reference);
        this.reservation = Objects.requireNonNull(reservation);
        this.mode = Objects.requireNonNull(mode);
        this.date = Objects.requireNonNull(date);
        this.montant = reservation.getPrix();
        this.statut = accepte ? StatutPaiement.ACCEPTE : StatutPaiement.REFUSE;
    }
    public String getReference() { return reference; }
    public Reservation getReservation() { return reservation; }
    public ModePaiement getMode() { return mode; }
    public BigDecimal getMontant() { return montant; }
    public Instant getDate() { return date; }
    public StatutPaiement getStatut() { return statut; }
    public void rembourser() {
        if (statut != StatutPaiement.ACCEPTE) throw new IllegalStateException("Paiement non remboursable.");
        statut = StatutPaiement.REMBOURSE;
    }
}
