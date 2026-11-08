package fr.train.service;

import fr.train.model.*;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;

/** Toutes les opérations sur les places d'une application partagent ce service. */
public final class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final Clock horloge;
    private final Duration delai;
    private final Queue<Attente> file = new ArrayDeque<>();

    /** Informations visibles par le client sur ses propres inscriptions. */
    public record InscriptionAttente(String voyageId, ClasseVoyage classe) { }

    private static final class Attente {
        private final String client;
        private final Voyage voyage;
        private final ClasseVoyage classe;
        private Attente(String client, Voyage voyage, ClasseVoyage classe) {
            this.client = client;
            this.voyage = voyage;
            this.classe = classe;
        }
    }

    public ReservationService(Clock horloge, Duration delai) {
        if (horloge == null || delai == null || delai.isZero() || delai.isNegative()) {
            throw new IllegalArgumentException("Horloge et délai positif obligatoires.");
        }
        this.horloge = horloge;
        this.delai = delai;
    }

    // La vérification et l'ajout sont réalisés sous le même verrou : deux threads
    // utilisant ce service ne peuvent donc pas attribuer simultanément la place.
    public synchronized Reservation reserver(String clientId, Voyage voyage, int wagon, int place) {
        expirer();
        if (clientId == null || clientId.isBlank() || voyage == null) throw new IllegalArgumentException("Client et voyage obligatoires.");
        if (voyage.estAnnule() || !voyage.getDepart().isAfter(LocalDateTime.now(horloge))) {
            throw new IllegalStateException("Voyage annulé ou départ déjà passé.");
        }
        Wagon choisi = verifierPlace(voyage, wagon, place);
        if (occupee(voyage, wagon, place, null)) throw new IllegalStateException("Cette place est déjà réservée.");
        Reservation reservation = new Reservation(UUID.randomUUID().toString(), clientId, voyage, wagon,
                place, voyage.prix(choisi.getClasse()), Instant.now(horloge).plus(delai));
        reservations.add(reservation);
        return reservation;
    }

    public synchronized void modifier(String clientId, Reservation reservation, int wagon, int place) {
        expirer();
        verifierProprietaire(clientId, reservation);
        if (!reservation.estActive()) throw new IllegalStateException("Réservation inactive.");
        if (reservation.getVoyage().estAnnule() || !reservation.getVoyage().getDepart().isAfter(LocalDateTime.now(horloge))) {
            throw new IllegalStateException("Voyage annulé ou départ déjà passé.");
        }
        Wagon choisi = verifierPlace(reservation.getVoyage(), wagon, place);
        if (occupee(reservation.getVoyage(), wagon, place, reservation)) throw new IllegalStateException("Cette place est déjà réservée.");
        if (reservation.getStatut() == StatutReservation.CONFIRMEE
                && reservation.getPrix().compareTo(reservation.getVoyage().prix(choisi.getClasse())) != 0) {
            throw new IllegalStateException("Une réservation payée ne peut pas changer de tarif.");
        }
        // On ne modifie l'ancienne place qu'après tous les contrôles.
        int ancienWagon = reservation.getNumeroWagon();
        int anciennePlace = reservation.getNumeroPlace();
        reservation.changerPlace(wagon, place, reservation.getVoyage().prix(choisi.getClasse()));
        if (ancienWagon != wagon || anciennePlace != place) {
            attribuerAttente(reservation.getVoyage(), ancienWagon, anciennePlace);
        }
    }

    public synchronized void annuler(String clientId, Reservation reservation) {
        expirer();
        verifierProprietaire(clientId, reservation);
        if (!reservation.estActive()) throw new IllegalStateException("Réservation déjà inactive.");
        reservation.changerStatut(StatutReservation.ANNULEE);
        attribuerAttente(reservation.getVoyage(), reservation.getNumeroWagon(), reservation.getNumeroPlace());
    }

    public synchronized void confirmer(String clientId, Reservation reservation) {
        expirer();
        verifierProprietaire(clientId, reservation);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException("La réservation n'est plus en attente de paiement.");
        }
        reservation.changerStatut(StatutReservation.CONFIRMEE);
    }

    public synchronized void verifierPaiement(String clientId, Reservation reservation) {
        expirer();
        verifierProprietaire(clientId, reservation);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException("La réservation n'est plus en attente de paiement.");
        }
    }

    public synchronized void expirer() {
        Instant maintenant = Instant.now(horloge);
        // Une attribution peut ajouter une réservation : on parcourt donc une copie.
        for (Reservation reservation : new ArrayList<>(reservations)) {
            if (reservation.getStatut() == StatutReservation.EN_ATTENTE && !reservation.getEcheance().isAfter(maintenant)) {
                reservation.changerStatut(StatutReservation.EXPIREE);
                attribuerAttente(reservation.getVoyage(), reservation.getNumeroWagon(), reservation.getNumeroPlace());
            }
        }
    }

    public synchronized void rejoindreAttente(String client, Voyage voyage, ClasseVoyage classe) {
        expirer();
        if (client == null || client.isBlank() || voyage == null || classe == null || voyage.estAnnule()
                || !voyage.getDepart().isAfter(LocalDateTime.now(horloge))) {
            throw new IllegalArgumentException("Client, classe ou voyage invalide.");
        }
        boolean classeExiste = false;
        for (Wagon wagon : voyage.getTrain().getWagons()) {
            if (wagon.getClasse() != classe) continue;
            classeExiste = true;
            for (int place = 1; place <= wagon.getCapacite(); place++) {
                if (!occupee(voyage, wagon.getNumero(), place, null)) {
                    throw new IllegalStateException("Une place est encore disponible dans cette classe.");
                }
            }
        }
        if (!classeExiste) throw new IllegalArgumentException("Classe absente du train.");
        for (Attente entree : file) {
            if (entree.client.equals(client) && entree.voyage.getIdentifiant().equals(voyage.getIdentifiant()) && entree.classe == classe) {
                throw new IllegalArgumentException("Vous êtes déjà inscrit dans cette file.");
            }
        }
        file.add(new Attente(client, voyage, classe));
    }

    public synchronized List<InscriptionAttente> inscriptionsAttente(String client) {
        verifierIdentifiantClient(client);
        expirer();
        List<InscriptionAttente> resultat = new ArrayList<>();
        for (Attente entree : file) {
            if (entree.client.equals(client)) {
                resultat.add(new InscriptionAttente(entree.voyage.getIdentifiant(), entree.classe));
            }
        }
        return List.copyOf(resultat);
    }

    /** Retire uniquement l'inscription correspondant au client, voyage et classe. */
    public synchronized void quitterAttente(String client, String voyageId, ClasseVoyage classe) {
        verifierIdentifiantClient(client);
        if (voyageId == null || voyageId.isBlank() || classe == null) {
            throw new IllegalArgumentException("Voyage et classe obligatoires.");
        }
        expirer();
        Iterator<Attente> iterateur = file.iterator();
        while (iterateur.hasNext()) {
            Attente entree = iterateur.next();
            if (entree.client.equals(client) && entree.voyage.getIdentifiant().equals(voyageId)
                    && entree.classe == classe) {
                iterateur.remove();
                return;
            }
        }
        throw new IllegalArgumentException("Inscription en attente introuvable.");
    }

    private void verifierIdentifiantClient(String client) {
        if (client == null || client.isBlank()) throw new IllegalArgumentException("Client obligatoire.");
    }

    private void attribuerAttente(Voyage voyage, int wagonNumero, int numeroPlace) {
        if (voyage.estAnnule() || !voyage.getDepart().isAfter(LocalDateTime.now(horloge))) return;
        Wagon wagon = verifierPlace(voyage, wagonNumero, numeroPlace);
        // Iterator retire uniquement le premier client éligible sans changer
        // l'ordre d'arrivée des autres membres de la file FIFO.
        Iterator<Attente> iterateur = file.iterator();
        while (iterateur.hasNext()) {
            Attente attente = iterateur.next();
            if (attente.voyage.getIdentifiant().equals(voyage.getIdentifiant()) && attente.classe == wagon.getClasse()) {
                iterateur.remove();
                reservations.add(new Reservation(UUID.randomUUID().toString(), attente.client, voyage, wagonNumero,
                        numeroPlace, voyage.prix(wagon.getClasse()), Instant.now(horloge).plus(delai)));
                return;
            }
        }
    }

    public synchronized List<Reservation> getReservations() { return List.copyOf(reservations); }

    /** Instantané des places occupées, après expiration des réservations en attente. */
    public synchronized List<Integer> placesOccupees(Voyage voyage, int numeroWagon) {
        if (voyage == null || voyage.getTrain().trouverWagon(numeroWagon) == null) {
            throw new IllegalArgumentException("Voyage ou wagon introuvable.");
        }
        expirer();
        Wagon wagon = voyage.getTrain().trouverWagon(numeroWagon);
        List<Integer> resultat = new ArrayList<>();
        for (int place = 1; place <= wagon.getCapacite(); place++) {
            if (occupee(voyage, numeroWagon, place, null)) resultat.add(place);
        }
        return List.copyOf(resultat);
    }

    private void verifierProprietaire(String clientId, Reservation reservation) {
        if (clientId == null || reservation == null || !reservations.contains(reservation) || !clientId.equals(reservation.getClientId())) {
            throw new SecurityException("Cette réservation ne vous appartient pas.");
        }
    }

    private Wagon verifierPlace(Voyage voyage, int numeroWagon, int place) {
        Wagon wagon = voyage.getTrain().trouverWagon(numeroWagon);
        if (wagon == null || !wagon.contientPlace(place)) throw new IllegalArgumentException("Wagon ou place inexistant.");
        return wagon;
    }

    private boolean occupee(Voyage voyage, int wagon, int place, Reservation ignoree) {
        for (Reservation r : reservations) {
            if (r != ignoree && r.estActive() && r.getVoyage().getIdentifiant().equals(voyage.getIdentifiant())
                    && r.getNumeroWagon() == wagon && r.getNumeroPlace() == place) return true;
        }
        return false;
    }
}
