package fr.train.model;

public final class Gare {
    private final String identifiant;
    private String nom;
    private String ville;
    private String adresse;

    public Gare(String identifiant, String nom, String ville, String adresse) {
        if (identifiant == null || identifiant.isBlank() || nom == null || nom.isBlank()
                || ville == null || ville.isBlank() || adresse == null || adresse.isBlank()) {
            throw new IllegalArgumentException("Tous les champs de la gare sont obligatoires.");
        }
        this.identifiant = identifiant.trim();
        this.nom = nom.trim();
        this.ville = ville.trim();
        this.adresse = adresse.trim();
    }
    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public String getAdresse() { return adresse; }
    /** Conserve l'objet référencé par les trajets existants. */
    public void modifier(String nom, String ville, String adresse) {
        if (nom == null || nom.isBlank() || ville == null || ville.isBlank() || adresse == null || adresse.isBlank()) {
            throw new IllegalArgumentException("Tous les champs de la gare sont obligatoires.");
        }
        this.nom = nom.trim();
        this.ville = ville.trim();
        this.adresse = adresse.trim();
    }
    @Override public String toString() { return nom + " (" + ville + ")"; }
}
