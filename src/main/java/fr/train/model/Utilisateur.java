package fr.train.model;

import java.util.Objects;

/** Identité d'un utilisateur ; le mot de passe en clair n'est jamais conservé. */
public final class Utilisateur {
    private final String identifiant;
    private final Role role;
    private String nom;
    private String email;
    private String empreinteMotDePasse;
    private boolean actif;

    public Utilisateur(String identifiant, String nom, String email, Role role,
                       String empreinteMotDePasse, boolean actif) {
        this.identifiant = Objects.requireNonNull(identifiant);
        this.nom = Objects.requireNonNull(nom);
        this.email = Objects.requireNonNull(email);
        this.role = Objects.requireNonNull(role);
        this.empreinteMotDePasse = Objects.requireNonNull(empreinteMotDePasse);
        this.actif = actif;
    }

    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getEmpreinteMotDePasse() { return empreinteMotDePasse; }
    public boolean estActif() { return actif; }
    public void modifierProfil(String nom, String email) { this.nom = nom; this.email = email; }
    public void modifierEmpreinte(String empreinte) { this.empreinteMotDePasse = empreinte; }
    public void desactiver() { actif = false; }
}
