package fr.train.service;

import fr.train.model.ModePaiement;
import fr.train.model.Paiement;
import fr.train.model.Reservation;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Paiements exclusivement fictifs : aucun renseignement bancaire n'est demandé. */
public final class PaiementService {
    private final ReservationService reservations;
    private final Clock horloge;
    private final List<Paiement> paiements = new ArrayList<>();

    public PaiementService(ReservationService reservations, Clock horloge) {
        this.reservations = java.util.Objects.requireNonNull(reservations);
        this.horloge = java.util.Objects.requireNonNull(horloge);
    }

    public Paiement payer(String clientId, Reservation reservation, ModePaiement mode, boolean accepte) {
        if (mode == null) throw new IllegalArgumentException("Mode de paiement obligatoire.");
        // Partager le verrou avec les annulations et les expirations évite de confirmer
        // un paiement après la libération de la place dans la même JVM.
        synchronized (reservations) {
            reservations.verifierPaiement(clientId, reservation);
            Paiement paiement = new Paiement(UUID.randomUUID().toString(), reservation, mode, Instant.now(horloge), accepte);
            if (accepte) reservations.confirmer(clientId, reservation);
            synchronized (paiements) { paiements.add(paiement); }
            return paiement;
        }
    }

    public void rembourser(String clientId, Paiement paiement) {
        synchronized (paiements) {
            if (paiement == null || !paiements.contains(paiement) || !paiement.getReservation().getClientId().equals(clientId)) {
                throw new SecurityException("Paiement introuvable ou non autorisé.");
            }
            paiement.rembourser();
        }
    }

    public List<Paiement> lister() {
        synchronized (paiements) { return List.copyOf(paiements); }
    }
}
