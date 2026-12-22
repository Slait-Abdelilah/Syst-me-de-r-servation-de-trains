import fr.train.console.ApplicationConsole;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TestConsole {
    public static void main(String[] args) throws Exception {
        String saisie = String.join("\n", "invalide", "1", "2", "Client", "client@example.test", "client1234",
                "3", "client@example.test", "client1234", "2", "V1", "texte", "2", "V1", "1", "1",
                "3", "0", "3", "admin@example.test", "demo1234", "2", "0", "0") + "\n";
        String resultat = executer(saisie);
        for (String attendu : new String[] {"Choix invalide.", "Rabat Ville", "Compte créé", "Connecté : Client",
                "Erreur :", "Réservation créée", "EN_ATTENTE", "Connecté : Administrateur", "Rapport des statistiques",
                "Réservations : 1", "Au revoir."}) {
            if (!resultat.contains(attendu)) throw new AssertionError("Manquant : " + attendu + "\n" + resultat);
        }
        String fin = executer("2\nNom\n");
        if (!fin.contains("Fin de la saisie.") || !fin.contains("Au revoir.")) throw new AssertionError("Fin de saisie");
        String recherche = executer(String.join("\n", "4", "RAB", "TAN", "2030-01-02", "2", "100", "08:00", "3",
                "4", "RAB", "TAN", "2030-01-02", "2", "50", "", "1",
                "4", "", "", "date invalide", "0") + "\n");
        for (String attendu : new String[] {"Identifiant | Départ", "V1 | Rabat Ville", "Aucun voyage ne correspond", "Erreur :", "Au revoir."}) {
            if (!recherche.contains(attendu)) throw new AssertionError("Recherche : " + attendu + "\n" + recherche);
        }
        String profil = executer(String.join("\n", "2", "Client", "client@example.test", "client1234",
                "3", "client@example.test", "client1234", "10", "V1", "2", "V1", "1", "1", "10", "V1",
                "11", "Nouveau Nom", "nouveau@example.test", "12", "mauvais", "nouveau1234",
                "12", "client1234", "nouveau1234", "0", "3", "nouveau@example.test", "nouveau1234", "0", "0") + "\n");
        for (String attendu : new String[] {"Place 1 : libre", "Place 1 : occupée", "Profil modifié.",
                "Ancien mot de passe incorrect", "Mot de passe modifié.", "Connecté : Nouveau Nom"}) {
            if (!profil.contains(attendu)) throw new AssertionError("Profil et plan : " + attendu + "\n" + profil);
        }
        String gares = executer(String.join("\n", "3", "admin@example.test", "demo1234", "4", "K", "Kenitra", "Kenitra", "Centre",
                "5", "K", "Kenitra Ville", "Kenitra", "Gare", "3", "Kenitra", "6", "RAB", "6", "K", "3", "Kenitra", "0", "0") + "\n");
        for (String attendu : new String[] {"Gare ajoutée.", "Gare modifiée.", "K | Kenitra Ville", "utilisée par un trajet", "Gare supprimée.", "Aucune gare trouvée."}) {
            if (!gares.contains(attendu)) throw new AssertionError("Gares : " + attendu + "\n" + gares);
        }
        String reseau = executer(String.join("\n", "3", "admin@example.test", "demo1234", "8", "TR", "TAN", "RAB", "7",
                "10", "REG1", "3", "12", "9", "10", "REG1", "3", "12", "0", "0") + "\n");
        for (String attendu : new String[] {"Trajet ajouté.", "TR | Tanger Ville", "Train ajouté.", "REG1 | REGIONAL | EN_SERVICE | 12 places", "Numéro de train déjà utilisé"}) {
            if (!reseau.contains(attendu)) throw new AssertionError("Réseau : " + attendu + "\n" + reseau);
        }
        String programmation = executer(String.join("\n", "3", "admin@example.test", "demo1234", "11", "V2", "RT", "TGV1",
                "2030-01-03T09:00", "2030-01-03T11:00", "150", "100", "1", "11", "V3", "RT", "TGV1",
                "2030-01-03T10:00", "2030-01-03T12:00", "150", "100", "0", "0") + "\n");
        for (String attendu : new String[] {"Voyage programmé.", "V2 | Rabat Ville", "déjà un voyage sur cette période"}) {
            if (!programmation.contains(attendu)) throw new AssertionError("Programmation : " + attendu + "\n" + programmation);
        }
        String attente = executer(String.join("\n", "2", "Client", "client@example.test", "client1234", "3", "client@example.test", "client1234",
                "13", "V1", "2", "0", "0") + "\n");
        if (!attente.contains("Une place est encore disponible")) throw new AssertionError("Liste d'attente : " + attente);
        StringBuilder complet = new StringBuilder("2\nClient\nclient@example.test\nclient1234\n3\nclient@example.test\nclient1234\n");
        for (int place = 1; place <= 20; place++) complet.append("2\nV1\n1\n").append(place).append('\n');
        complet.append("13\nV1\n2\n13\nV1\n2\n16\n17\nV1\n2\n16\n17\nV1\n2\n0\n0\n");
        String file = executer(complet.toString());
        if (!file.contains("Inscription sur la liste d'attente effectuée") || !file.contains("déjà inscrit dans cette file")) {
            throw new AssertionError("Inscription en attente : " + file);
        }
        for (String attendu : new String[] {"Voyage V1 | DEUXIEME_CLASSE", "Inscription en liste d'attente supprimée.",
                "Aucune inscription en liste d'attente.", "Inscription en attente introuvable."}) {
            if (!file.contains(attendu)) throw new AssertionError("Gestion de l'attente : " + attendu + "\n" + file);
        }
        String comptes = executer(String.join("\n", "2", "Client", "client@example.test", "client1234",
                "3", "admin@example.test", "demo1234", "13", "14", "admin@example.test", "14",
                "client@example.test", "13", "0", "3", "client@example.test", "client1234", "0") + "\n");
        for (String attendu : new String[] {"client@example.test | Client | CLIENT | ACTIF",
                "Impossible de désactiver son propre compte", "Compte désactivé.",
                "client@example.test | Client | CLIENT | DÉSACTIVÉ", "compte désactivé"}) {
            if (!comptes.contains(attendu)) throw new AssertionError("Comptes : " + attendu + "\n" + comptes);
        }
        String wagon = executer(String.join("\n", "3", "admin@example.test", "demo1234",
                "15", "TGV1", "3", "1", "8", "9", "15", "TGV1", "3", "1", "8", "0", "0") + "\n");
        for (String attendu : new String[] {"Wagon ajouté.", "TGV1 | TGV | EN_SERVICE | 38 places", "numéro déjà utilisé"}) {
            if (!wagon.contains(attendu)) throw new AssertionError("Wagon : " + attendu + "\n" + wagon);
        }
        String etatTrain = executer(String.join("\n", "3", "admin@example.test", "demo1234", "16", "TGV1", "2",
                "9", "11", "V2", "RT", "TGV1", "2030-01-03T09:00", "2030-01-03T11:00", "150", "100",
                "16", "TGV1", "1", "0", "0") + "\n");
        for (String attendu : new String[] {"État du train modifié.", "TGV1 | TGV | EN_MAINTENANCE", "Train indisponible."}) {
            if (!etatTrain.contains(attendu)) throw new AssertionError("État du train : " + attendu + "\n" + etatTrain);
        }
        Path dossier = Files.createTempDirectory("rapport-console-");
        Path rapport = dossier.resolve("rapport.txt");
        try {
            String export = executer(String.join("\n", "3", "admin@example.test", "demo1234",
                    "12", "", "12", dossier.toString(),
                    "12", rapport.toString(), "0", "0") + "\n");
            for (String attendu : new String[] {"Chemin obligatoire", "Erreur d'export", "Rapport exporté."}) {
                if (!export.contains(attendu)) throw new AssertionError("Export : " + attendu + "\n" + export);
            }
            String contenu = Files.readString(rapport, StandardCharsets.UTF_8);
            if (!contenu.contains("Rapport des statistiques") || !contenu.contains("Voyages : 1")) {
                throw new AssertionError("Contenu du rapport : " + contenu);
            }
        } finally {
            Files.deleteIfExists(rapport);
            Files.deleteIfExists(dossier);
        }
        System.out.println("Tests de la console : réussis.");
    }

    private static String executer(String saisie) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        new ApplicationConsole(new ByteArrayInputStream(saisie.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(sortie, true, StandardCharsets.UTF_8),
                Clock.fixed(Instant.parse("2030-01-01T12:00:00Z"), ZoneOffset.UTC)).executer();
        return sortie.toString(StandardCharsets.UTF_8);
    }
}
