package fr.train.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Train {
    private final String numero;
    private final TypeTrain type;
    private EtatTrain etat;
    private final List<Wagon> wagons = new ArrayList<>();

    public Train(String numero) {
        this(numero, TypeTrain.REGIONAL, EtatTrain.EN_SERVICE);
    }

    public Train(String numero, TypeTrain type, EtatTrain etat) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numéro du train est obligatoire.");
        }
        this.numero = numero.trim();
        this.type = java.util.Objects.requireNonNull(type);
        this.etat = java.util.Objects.requireNonNull(etat);
    }

    public void ajouterWagon(Wagon wagon) {
        if (wagon == null || trouverWagon(wagon.getNumero()) != null) {
            throw new IllegalArgumentException("Wagon absent ou numéro déjà utilisé.");
        }
        wagons.add(wagon);
    }

    public Wagon trouverWagon(int numeroWagon) {
        for (Wagon wagon : wagons) {
            if (wagon.getNumero() == numeroWagon) return wagon;
        }
        return null;
    }

    public int calculerCapacite() {
        int total = 0;
        for (Wagon wagon : wagons) total = Math.addExact(total, wagon.getCapacite());
        return total;
    }

    public String getNumero() { return numero; }
    public TypeTrain getType() { return type; }
    public EtatTrain getEtat() { return etat; }
    public void setEtat(EtatTrain etat) { this.etat = java.util.Objects.requireNonNull(etat); }
    public List<Wagon> getWagons() { return Collections.unmodifiableList(wagons); }
}
