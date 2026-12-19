package fr.train.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Lecture UTF-8 et remplacement prudent d'un fichier texte. */
public final class FichierUtil {
    private FichierUtil() { }

    public static List<String> lire(Path fichier) throws IOException {
        List<String> lignes = new ArrayList<>();
        if (!Files.exists(fichier)) return lignes;
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) lignes.add(ligne);
        }
        return lignes;
    }

    public static void remplacer(Path fichier, List<String> lignes) throws IOException {
        Path destination = fichier.toAbsolutePath();
        Path dossier = destination.getParent();
        Files.createDirectories(dossier);
        Path temporaire = Files.createTempFile(dossier, ".sauvegarde-", ".tmp");
        try {
            try (BufferedWriter redacteur = Files.newBufferedWriter(temporaire, StandardCharsets.UTF_8)) {
                for (String ligne : lignes) {
                    redacteur.write(ligne);
                    redacteur.newLine();
                }
            }
            try {
                Files.move(temporaire, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erreur) {
                // Certains systèmes de fichiers ne proposent pas le déplacement atomique.
                Files.move(temporaire, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }
    }
}
