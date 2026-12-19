import fr.train.util.FichierUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class TestFichiers {
    public static void main(String[] args) throws Exception {
        Path dossier = Files.createTempDirectory("trains-tests-");
        Path fichier = dossier.resolve("donnees.txt");
        try {
            if (!FichierUtil.lire(fichier).isEmpty()) throw new AssertionError("Fichier absent");
            List<String> donnees = List.of("Rabat", "Kénitra", "Casablanca");
            FichierUtil.remplacer(fichier, donnees);
            if (!FichierUtil.lire(fichier).equals(donnees)) throw new AssertionError("Lecture UTF-8");
            FichierUtil.remplacer(fichier, List.of("Tanger"));
            if (!FichierUtil.lire(fichier).equals(List.of("Tanger"))) throw new AssertionError("Remplacement");
            System.out.println("Tests des fichiers : réussis.");
        } finally {
            Files.deleteIfExists(fichier);
            Files.deleteIfExists(dossier);
        }
    }
}
