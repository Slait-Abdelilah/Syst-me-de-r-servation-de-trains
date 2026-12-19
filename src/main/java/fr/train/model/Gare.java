package fr.train.model;

public final class Gare {
    private final String identifiant;
    private final String nom;
    private final String ville;
    private final String adresse;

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
    @Override public String toString() { return nom + " (" + ville + ")"; }
}
