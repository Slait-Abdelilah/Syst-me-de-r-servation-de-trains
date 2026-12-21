package fr.train.service;

import fr.train.model.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Objects;
import java.nio.file.Path;
import java.io.IOException;
import fr.train.util.FichierUtil;

public final class StatistiqueService {
    /** Les totaux et classements portent sur toutes les réservations, quel que soit leur statut. */
    public String rapport(UtilisateurService comptes, Utilisateur administrateur, List<Train> trains,
                          List<Voyage> voyages, List<Reservation> reservations, List<Paiement> paiements) {
        Objects.requireNonNull(comptes).verifierAdministrateur(administrateur);
        Objects.requireNonNull(trains); Objects.requireNonNull(voyages);
        Objects.requireNonNull(reservations); Objects.requireNonNull(paiements);
        long clients = comptes.lister().stream().filter(u -> u.getRole() == Role.CLIENT).count();
        long confirmees = reservations.stream().filter(r -> r.getStatut() == StatutReservation.CONFIRMEE).count();
        long annulees = reservations.stream().filter(r -> r.getStatut() == StatutReservation.ANNULEE).count();
        BigDecimal encaisse = encaissements(paiements);
        BigDecimal rembourse = remboursements(paiements);
        StringBuilder texte = new StringBuilder("Rapport des statistiques\n")
                .append("Clients : ").append(clients).append("\nTrains : ").append(trains.size())
                .append("\nVoyages : ").append(voyages.size()).append("\nRéservations : ").append(reservations.size())
                .append("\nConfirmations actuelles : ").append(confirmees).append("\nAnnulations : ").append(annulees)
                .append("\nEncaissements : ").append(encaisse).append(" MAD\nRemboursements : ").append(rembourse)
                .append(" MAD\nRecettes nettes : ").append(encaisse.subtract(rembourse)).append(" MAD\n");
        Map<String, Long> trajets = new TreeMap<>();
        Map<String, Long> clientsActifs = new TreeMap<>();
        for (Reservation reservation : reservations) {
            Trajet trajet = reservation.getVoyage().getTrajet();
            if (trajet != null) trajets.merge(trajet.getIdentifiant(), 1L, Long::sum);
            clientsActifs.merge(reservation.getClientId(), 1L, Long::sum);
        }
        texte.append("Trajet le plus réservé : ").append(premier(trajets))
                .append("\nClient le plus actif : ").append(premier(clientsActifs))
                .append("\nTaux de remplissage par voyage :\n");
        for (Voyage voyage : voyages) {
            texte.append(voyage.getIdentifiant()).append(" : ").append(tauxRemplissage(voyage, reservations)).append(" %\n");
        }
        return texte.toString();
    }

    /** En cas d'égalité, l'identifiant alphabétiquement premier est retenu. */
    private String premier(Map<String, Long> comptes) {
        String meilleur = "Aucun";
        long maximum = 0;
        for (Map.Entry<String, Long> entree : comptes.entrySet()) {
            if (entree.getValue() > maximum) {
                meilleur = entree.getKey();
                maximum = entree.getValue();
            }
        }
        return meilleur;
    }

    public void exporter(UtilisateurService comptes, Utilisateur administrateur, List<Train> trains,
                         List<Voyage> voyages, List<Reservation> reservations, List<Paiement> paiements,
                         Path fichier) throws IOException {
        FichierUtil.remplacer(fichier, List.of(rapport(comptes, administrateur, trains, voyages, reservations, paiements)));
    }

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
