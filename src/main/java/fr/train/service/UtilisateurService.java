package fr.train.service;

import fr.train.model.Role;
import fr.train.model.Utilisateur;
import fr.train.util.MotDePasseUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Gestion en mémoire des comptes et des droits. */
public final class UtilisateurService {
    private final List<Utilisateur> utilisateurs = new ArrayList<>();

    public synchronized Utilisateur inscrireClient(String nom, String email, char[] motDePasse) {
        return creer(nom, email, motDePasse, Role.CLIENT);
    }

    /** À utiliser uniquement lors de l'initialisation d'une nouvelle installation. */
    public synchronized Utilisateur initialiserAdministrateur(String nom, String email, char[] motDePasse) {
        if (!utilisateurs.isEmpty()) throw new IllegalStateException("L'initialisation a déjà eu lieu.");
        return creer(nom, email, motDePasse, Role.ADMINISTRATEUR);
    }

    private Utilisateur creer(String nom, String email, char[] motDePasse, Role role) {
        String nomValide = validerNom(nom);
        String emailValide = validerEmail(email);
        verifierEmailDisponible(emailValide, null);
        Utilisateur utilisateur = new Utilisateur(UUID.randomUUID().toString(), nomValide, emailValide,
                role, MotDePasseUtil.creer(motDePasse), true);
        utilisateurs.add(utilisateur);
        return utilisateur;
    }

    public synchronized Utilisateur connecter(String email, char[] motDePasse) {
        if (email == null) throw new IllegalArgumentException("Identifiants incorrects.");
        for (Utilisateur utilisateur : utilisateurs) {
            if (utilisateur.getEmail().equalsIgnoreCase(email.trim()) && utilisateur.estActif()
                    && MotDePasseUtil.verifier(motDePasse, utilisateur.getEmpreinteMotDePasse())) return utilisateur;
        }
        throw new IllegalArgumentException("Identifiants incorrects ou compte désactivé.");
    }

    public synchronized void modifierProfil(Utilisateur utilisateur, String nom, String email) {
        verifierCompte(utilisateur);
        String nomValide = validerNom(nom);
        String emailValide = validerEmail(email);
        verifierEmailDisponible(emailValide, utilisateur);
        utilisateur.modifierProfil(nomValide, emailValide);
    }

    public synchronized void modifierMotDePasse(Utilisateur utilisateur, char[] ancien, char[] nouveau) {
        verifierCompte(utilisateur);
        if (!MotDePasseUtil.verifier(ancien, utilisateur.getEmpreinteMotDePasse())) {
            throw new IllegalArgumentException("Ancien mot de passe incorrect.");
        }
        utilisateur.modifierEmpreinte(MotDePasseUtil.creer(nouveau));
    }

    public synchronized void desactiver(Utilisateur administrateur, Utilisateur cible) {
        verifierCompte(administrateur);
        if (administrateur.getRole() != Role.ADMINISTRATEUR) throw new SecurityException("Droits administrateur requis.");
        if (cible == null || !utilisateurs.contains(cible)) throw new IllegalArgumentException("Compte introuvable.");
        if (cible == administrateur) throw new IllegalArgumentException("Impossible de désactiver son propre compte.");
        cible.desactiver();
    }

    public synchronized List<Utilisateur> lister() { return List.copyOf(utilisateurs); }

    public synchronized void verifierAdministrateur(Utilisateur utilisateur) {
        verifierCompte(utilisateur);
        if (utilisateur.getRole() != Role.ADMINISTRATEUR) {
            throw new SecurityException("Droits administrateur requis.");
        }
    }

    private void verifierCompte(Utilisateur utilisateur) {
        if (utilisateur == null || !utilisateurs.contains(utilisateur) || !utilisateur.estActif()) {
            throw new SecurityException("Compte inconnu ou désactivé.");
        }
    }

    private void verifierEmailDisponible(String email, Utilisateur ignore) {
        for (Utilisateur utilisateur : utilisateurs) {
            if (utilisateur != ignore && utilisateur.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
            }
        }
    }

    private String validerNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire.");
        return nom.trim();
    }

    private String validerEmail(String email) {
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
