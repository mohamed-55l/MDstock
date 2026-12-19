package com.gestionmedicale.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modèle représentant un accessoire médical en stock.
 */
public class Accessoire {

    private int id;
    private String reference;
    private String nom;
    private int categorieId;
    private String categorieNom; // Join
    private String marque;
    private String description;
    private int quantiteActuelle;
    private int quantiteMinimale;
    private double prixUnitaire;
    private LocalDate dateExpiration;
    private String emplacement;
    private String codeBarres;
    private String photoPath;
    private String dateCreation;

    public Accessoire() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getQuantiteActuelle() { return quantiteActuelle; }
    public void setQuantiteActuelle(int quantiteActuelle) { this.quantiteActuelle = quantiteActuelle; }

    public int getQuantiteMinimale() { return quantiteMinimale; }
    public void setQuantiteMinimale(int quantiteMinimale) { this.quantiteMinimale = quantiteMinimale; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }

    public String getEmplacement() { return emplacement; }
    public void setEmplacement(String emplacement) { this.emplacement = emplacement; }

    public String getCodeBarres() { return codeBarres; }
    public void setCodeBarres(String codeBarres) { this.codeBarres = codeBarres; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    // ---- Méthodes métier ----

    /** Vrai si le stock est à zéro */
    public boolean isRupture() {
        return quantiteActuelle == 0;
    }

    /** Vrai si le stock est inférieur ou égal au seuil minimal */
    public boolean isStockFaible() {
        return quantiteActuelle > 0 && quantiteActuelle <= quantiteMinimale;
    }

    /** Vrai si la date d'expiration est dépassée */
    public boolean isExpire() {
        return dateExpiration != null && dateExpiration.isBefore(LocalDate.now());
    }

    /** Vrai si le produit expire dans moins de 30 jours */
    public boolean isBientotExpire() {
        if (dateExpiration == null) return false;
        LocalDate dans30j = LocalDate.now().plusDays(30);
        return !isExpire() && dateExpiration.isBefore(dans30j);
    }

    /**
     * Statut d'alerte : NORMAL, FAIBLE, RUPTURE, EXPIRE, BIENTOT_EXPIRE
     */
    public String getStatutAlerte() {
        if (isExpire()) return "EXPIRE";
        if (isRupture()) return "RUPTURE";
        if (isBientotExpire()) return "BIENTOT_EXPIRE";
        if (isStockFaible()) return "FAIBLE";
        return "NORMAL";
    }

    public double getValeurTotale() {
        return quantiteActuelle * prixUnitaire;
    }

    @Override
    public String toString() {
        return "[" + reference + "] " + nom;
    }
}
