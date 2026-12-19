package com.gestionmedicale.model;

/**
 * Modèle représentant un fournisseur d'accessoires médicaux.
 */
public class Fournisseur {

    private int id;
    private String nom;
    private String telephone;
    private String email;
    private String adresse;
    private String responsable;

    public Fournisseur() {}

    public Fournisseur(int id, String nom, String telephone, String email,
                       String adresse, String responsable) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
        this.responsable = responsable;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    @Override
    public String toString() { return nom; }
}
