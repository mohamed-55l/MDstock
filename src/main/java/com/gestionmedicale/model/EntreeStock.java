package com.gestionmedicale.model;

/**
 * Modèle représentant une entrée de stock (livraison d'un fournisseur).
 */
public class EntreeStock {

    private int id;
    private int accessoireId;
    private String accessoireNom;   // Join
    private String accessoireRef;   // Join
    private int fournisseurId;
    private String fournisseurNom;  // Join
    private int quantite;
    private double prix;
    private String dateEntree;
    private String observation;
    private int utilisateurId;
    private String utilisateurNom;  // Join

    public EntreeStock() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAccessoireId() { return accessoireId; }
    public void setAccessoireId(int accessoireId) { this.accessoireId = accessoireId; }

    public String getAccessoireNom() { return accessoireNom; }
    public void setAccessoireNom(String accessoireNom) { this.accessoireNom = accessoireNom; }

    public String getAccessoireRef() { return accessoireRef; }
    public void setAccessoireRef(String accessoireRef) { this.accessoireRef = accessoireRef; }

    public int getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(int fournisseurId) { this.fournisseurId = fournisseurId; }

    public String getFournisseurNom() { return fournisseurNom; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public String getDateEntree() { return dateEntree; }
    public void setDateEntree(String dateEntree) { this.dateEntree = dateEntree; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getUtilisateurNom() { return utilisateurNom; }
    public void setUtilisateurNom(String utilisateurNom) { this.utilisateurNom = utilisateurNom; }

    public double getMontantTotal() { return quantite * prix; }
}
