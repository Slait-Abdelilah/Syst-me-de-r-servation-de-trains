package fr.train.model;

import java.util.Objects;

/** Un wagon possède des places numérotées de 1 à sa capacité. */
public final class Wagon {
    private final int numero;
    private final ClasseVoyage classe;
    private final int capacite;

    public Wagon(int numero, ClasseVoyage classe, int capacite) {
        if (numero < 1 || capacite < 1) {
            throw new IllegalArgumentException("Le numéro et la capacité doivent être positifs.");
        }
        this.numero = numero;
        this.classe = Objects.requireNonNull(classe, "La classe est obligatoire.");
        this.capacite = capacite;
    }

    public int getNumero() { return numero; }
    public ClasseVoyage getClasse() { return classe; }
    public int getCapacite() { return capacite; }
    public boolean contientPlace(int place) { return place >= 1 && place <= capacite; }
}
