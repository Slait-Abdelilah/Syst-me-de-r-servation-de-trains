import fr.train.model.*;
import fr.train.service.*;
import java.util.List;

public final class TestReseau {
    public static void main(String[] args) {
        UtilisateurService comptes = new UtilisateurService();
        Utilisateur admin = comptes.initialiserAdministrateur("Admin", "admin@example.test", "admin1234".toCharArray());
        Utilisateur client = comptes.inscrireClient("Client", "client@example.test", "client1234".toCharArray());
        ReseauService reseau = new ReseauService(comptes);
        Gare rabat = new Gare("R", "Rabat Ville", "Rabat", "Centre");
        Gare tanger = new Gare("T", "Tanger Ville", "Tanger", "Centre");
        echec(SecurityException.class, () -> reseau.ajouterGare(client, rabat));
        reseau.ajouterGare(admin, rabat);
        reseau.ajouterGare(admin, tanger);
        echec(IllegalArgumentException.class, () -> reseau.ajouterGare(admin, new Gare("R", "Autre", "Rabat", "Centre")));
        Trajet trajet = reseau.ajouterTrajet(admin, "RT", "R", "T");
        echec(IllegalArgumentException.class, () -> reseau.ajouterTrajet(admin, "RT", "R", "T"));
        echec(IllegalArgumentException.class, () -> reseau.ajouterTrajet(admin, "RR", "R", "R"));
        echec(IllegalArgumentException.class, () -> reseau.ajouterTrajet(admin, "RX", "R", "X"));
        echec(SecurityException.class, () -> reseau.modifierGare(client, "R", "Nouveau", "Rabat", "Centre"));
        echec(IllegalArgumentException.class, () -> reseau.modifierGare(admin, "R", "", "Rabat", "Centre"));
        if (!rabat.getNom().equals("Rabat Ville")) throw new AssertionError("Modification invalide appliquée");
        reseau.modifierGare(admin, "R", "Rabat Agdal", "Rabat", "Agdal");
        if (!trajet.getDepart().getNom().equals("Rabat Agdal")) throw new AssertionError("Trajet non actualisé");
        if (!reseau.rechercherGares("rABat").equals(List.of(rabat))) throw new AssertionError("Recherche");
        echec(IllegalStateException.class, () -> reseau.supprimerGare(admin, "R"));
        Gare kenitra = new Gare("K", "Kénitra", "Kénitra", "Centre");
        reseau.ajouterGare(admin, kenitra);
        reseau.supprimerGare(admin, "K");
        echec(IllegalArgumentException.class, () -> reseau.ajouterGare(admin, kenitra));
        Train train = new Train("T1");
        echec(SecurityException.class, () -> reseau.ajouterTrain(client, train));
        reseau.ajouterTrain(admin, train);
        echec(IllegalArgumentException.class, () -> reseau.ajouterTrain(admin, new Train("T1")));
        Wagon wagon = new Wagon(1, ClasseVoyage.PREMIERE_CLASSE, 10);
        echec(SecurityException.class, () -> reseau.ajouterWagon(client, "T1", wagon));
        echec(IllegalArgumentException.class, () -> reseau.ajouterWagon(admin, "absent", wagon));
        reseau.ajouterWagon(admin, "T1", wagon);
        echec(IllegalArgumentException.class, () -> reseau.ajouterWagon(admin, "T1", wagon));
        if (train.calculerCapacite() != 10) throw new AssertionError("Capacité après ajout");
        echec(SecurityException.class, () -> reseau.modifierEtatTrain(client, "T1", EtatTrain.EN_MAINTENANCE));
        echec(IllegalArgumentException.class, () -> reseau.modifierEtatTrain(admin, "absent", EtatTrain.EN_MAINTENANCE));
        reseau.modifierEtatTrain(admin, "T1", EtatTrain.EN_MAINTENANCE);
        if (train.getEtat() != EtatTrain.EN_MAINTENANCE) throw new AssertionError("État du train");
        VoyageService voyages = new VoyageService(comptes);
        java.time.LocalDateTime depart = java.time.LocalDateTime.of(2030, 1, 1, 10, 0);
        Voyage voyage = new Voyage("V", trajet, train, depart, depart.plusHours(1), java.math.BigDecimal.TEN, java.math.BigDecimal.TEN);
        echec(IllegalArgumentException.class, () -> voyages.programmer(admin, voyage));
        reseau.modifierEtatTrain(admin, "T1", EtatTrain.EN_SERVICE);
        voyages.programmer(admin, voyage);
        if (!reseau.listerTrains().equals(List.of(train)) || !reseau.listerTrajets().equals(List.of(trajet))) throw new AssertionError("Listes");
        echec(UnsupportedOperationException.class, () -> reseau.listerTrains().clear());
        System.out.println("Tests du réseau : réussis.");
    }

    private static void echec(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable erreur) {
            if (type.isInstance(erreur)) return;
            throw new AssertionError(erreur);
        }
        throw new AssertionError("Exception attendue : " + type.getSimpleName());
    }
}
