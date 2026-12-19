package fr.train.service;

import fr.train.model.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class StatistiqueService {
    public BigDecimal encaissements(List<Paiement> paiements) {
        BigDecimal total = BigDecimal.ZERO;
        for (Paiement paiement : paiements) {
            if (paiement.getStatut() != StatutPaiement.REFUSE) total = total.add(paiement.getMontant());
        }
        return total;
    }

    public BigDecimal remboursements(List<Paiement> paiements) {
        BigDecimal total = BigDecimal.ZERO;
        for (Paiement paiement : paiements) {
            if (paiement.getStatut() == StatutPaiement.REMBOURSE) total = total.add(paiement.getMontant());
        }
        return total;
    }

    public BigDecimal tauxRemplissage(Voyage voyage, List<Reservation> reservations) {
        int capacite = voyage.getTrain().calculerCapacite();
        if (capacite == 0) return BigDecimal.ZERO;
        int confirmees = 0;
        for (Reservation reservation : reservations) {
            if (reservation.getVoyage().getIdentifiant().equals(voyage.getIdentifiant())
                    && reservation.getStatut() == StatutReservation.CONFIRMEE) confirmees++;
        }
        return BigDecimal.valueOf(confirmees).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(capacite), 2, RoundingMode.HALF_UP);
    }
}
