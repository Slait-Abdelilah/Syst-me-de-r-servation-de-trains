package fr.train.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2 dérive une empreinte à partir du mot de passe et d'un sel unique. */
public final class MotDePasseUtil {
    private static final int ITERATIONS = 210_000;
    private static final int LONGUEUR_BITS = 256;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private MotDePasseUtil() { }

    public static String creer(char[] motDePasse) {
        if (motDePasse == null || motDePasse.length < 8) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 8 caractères.");
        }
        byte[] sel = new byte[16];
        ALEATOIRE.nextBytes(sel);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(sel) + ":"
                + Base64.getEncoder().encodeToString(deriver(motDePasse, sel, ITERATIONS));
    }

    public static boolean verifier(char[] motDePasse, String enregistrement) {
        if (motDePasse == null || enregistrement == null) return false;
        try {
            String[] parties = enregistrement.split(":", -1);
            if (parties.length != 3) return false;
            int iterations = Integer.parseInt(parties[0]);
            if (iterations < 1 || iterations > 2_000_000) return false;
            byte[] sel = Base64.getDecoder().decode(parties[1]);
            byte[] attendu = Base64.getDecoder().decode(parties[2]);
            if (sel.length != 16 || attendu.length != LONGUEUR_BITS / 8) return false;
            return MessageDigest.isEqual(attendu, deriver(motDePasse, sel, iterations));
        } catch (IllegalArgumentException erreur) {
            return false;
        }
    }

    private static byte[] deriver(char[] motDePasse, byte[] sel, int iterations) {
        PBEKeySpec specification = new PBEKeySpec(motDePasse, sel, iterations, LONGUEUR_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException erreur) {
            throw new IllegalStateException("PBKDF2 n'est pas disponible dans ce JDK.", erreur);
        } finally {
            specification.clearPassword();
        }
    }
}
