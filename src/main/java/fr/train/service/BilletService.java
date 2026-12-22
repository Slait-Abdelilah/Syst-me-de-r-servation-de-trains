package fr.train.service;

import fr.train.model.*;
import fr.train.util.FichierUtil;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class BilletService {
    public String afficher(String clientId, String nomVoyageur, Reservation reservation) {
        if (clientId == null || reservation == null || !clientId.equals(reservation.getClientId())) {
            throw new SecurityException("Ce billet ne vous appartient pas.");
        }
        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new IllegalStateException("Un billet nécessite une réservation confirmée.");
        }
        Voyage voyage = reservation.getVoyage();
        Trajet trajet = voyage.getTrajet();
        if (trajet == null) throw new IllegalStateException("Le trajet de ce voyage est absent.");
        Wagon wagon = voyage.getTrain().trouverWagon(reservation.getNumeroWagon());
        return "Billet : " + reservation.getReference() + "\nVoyageur : " + nomVoyageur
                + "\nVoyage : " + voyage.getIdentifiant()
                + "\nTrain : " + voyage.getTrain().getNumero()
                + "\nDépart : " + trajet.getDepart() + " " + voyage.getDepart()
                + "\nArrivée : " + trajet.getArrivee() + " " + voyage.getArrivee()
                + "\nWagon : " + wagon.getNumero() + " | Place : " + reservation.getNumeroPlace()
                + "\nClasse : " + wagon.getClasse() + " | Prix : " + reservation.getPrix() + " MAD"
                + "\nStatut : " + reservation.getStatut();
    }

    public void exporter(String clientId, String nomVoyageur, Reservation reservation, Path fichier) throws IOException {
        FichierUtil.remplacer(fichier, List.of(afficher(clientId, nomVoyageur, reservation)));
    }
}
