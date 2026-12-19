package com.gestionmedicale.model;

/**
 * Modèle représentant un service hospitalier (Urgences, Bloc opératoire, etc.).
 */
public class Service {

    private int id;
    private String nom;
    private String description;

    public Service() {}

    public Service(int id, String nom, String description) {
        this.id = id;
        this.nom = nom;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return nom; }
}
