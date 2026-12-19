import fr.train.model.Utilisateur;
import fr.train.service.UtilisateurService;
import fr.train.util.MotDePasseUtil;

public final class TestUtilisateurs {
    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void erreurAttendue(Class<? extends Throwable> type, Runnable operation) {
        try { operation.run(); } catch (Throwable erreur) {
            if (type.isInstance(erreur)) return;
            throw new AssertionError("Exception inattendue", erreur);
        }
        throw new AssertionError("Exception attendue : " + type.getSimpleName());
    }

    public static void main(String[] args) {
        UtilisateurService service = new UtilisateurService();
        Utilisateur admin = service.initialiserAdministrateur("Admin", "admin@example.test", "admin1234".toCharArray());
        Utilisateur client = service.inscrireClient("Client", "client@example.test", "client1234".toCharArray());
        verifier(!client.getIdentifiant().equals(admin.getIdentifiant()), "Identifiants uniques");
        verifier(service.connecter("CLIENT@example.test", "client1234".toCharArray()) == client, "Connexion correcte");
        erreurAttendue(IllegalArgumentException.class, () -> service.connecter("client@example.test", "incorrect".toCharArray()));
        erreurAttendue(IllegalArgumentException.class, () -> service.inscrireClient("Autre", "CLIENT@example.test", "12345678".toCharArray()));
        erreurAttendue(SecurityException.class, () -> service.desactiver(client, admin));
        String premiere = MotDePasseUtil.creer("motdepasse".toCharArray());
        String deuxieme = MotDePasseUtil.creer("motdepasse".toCharArray());
        verifier(!premiere.equals(deuxieme), "Les sels doivent différer");
        verifier(MotDePasseUtil.verifier("motdepasse".toCharArray(), premiere), "Empreinte correcte");
        verifier(!MotDePasseUtil.verifier("mauvais".toCharArray(), premiere), "Mot de passe incorrect");
        service.modifierMotDePasse(client, "client1234".toCharArray(), "nouveau1234".toCharArray());
        verifier(service.connecter("client@example.test", "nouveau1234".toCharArray()) == client, "Modification mot de passe");
        service.desactiver(admin, client);
        erreurAttendue(IllegalArgumentException.class, () -> service.connecter("client@example.test", "nouveau1234".toCharArray()));
        System.out.println("Tests des utilisateurs : réussis.");
    }
}
