import fr.train.model.*;
import fr.train.service.UtilisateurService;
import fr.train.service.VoyageService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public final class TestVoyages {
    public static void main(String[] args) {
        UtilisateurService comptes = new UtilisateurService();
        Utilisateur admin = comptes.initialiserAdministrateur("Admin", "admin@example.test", "admin1234".toCharArray());
        Utilisateur client = comptes.inscrireClient("Client", "client@example.test", "client1234".toCharArray());
        Gare rabat = new Gare("R", "Rabat Ville", "Rabat", "Centre");
        Gare tanger = new Gare("T", "Tanger Ville", "Tanger", "Centre");
        Trajet trajet = new Trajet("RT", rabat, tanger);
        Train train = new Train("TGV001", TypeTrain.TGV, EtatTrain.EN_SERVICE);
        train.ajouterWagon(new Wagon(1, ClasseVoyage.DEUXIEME_CLASSE, 20));
        LocalDateTime depart = LocalDateTime.of(2030, 1, 2, 8, 0);
        Voyage premier = new Voyage("V101", trajet, train, depart, depart.plusMinutes(85), new BigDecimal("150"), new BigDecimal("120"));
        Voyage second = new Voyage("V102", trajet, train, depart.plusMinutes(135), depart.plusMinutes(235), new BigDecimal("140"), new BigDecimal("95"));
        Voyage conflit = new Voyage("V103", trajet, train, depart.plusMinutes(10), depart.plusHours(2), new BigDecimal("150"), new BigDecimal("120"));
        VoyageService service = new VoyageService(comptes);
        echec(SecurityException.class, () -> service.programmer(client, premier));
        service.programmer(admin, premier);
        echec(IllegalArgumentException.class, () -> service.programmer(admin, conflit));
        service.programmer(admin, second);
        List<Voyage> resultat = service.rechercher("R", "T", LocalDate.of(2030, 1, 2), ClasseVoyage.DEUXIEME_CLASSE,
                new BigDecimal("100"), null, Comparator.comparing(Voyage::getDepart));
        if (resultat.size() != 1 || resultat.get(0) != second) throw new AssertionError("Filtre du prix");
        System.out.println("Tests des voyages : réussis.");
    }

    private static void echec(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError(e);
        }
        throw new AssertionError("Exception attendue : " + type.getSimpleName());
    }
}
