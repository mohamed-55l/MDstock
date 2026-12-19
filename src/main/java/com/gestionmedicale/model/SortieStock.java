package com.gestionmedicale.model;

/**
 * Modèle représentant une sortie de stock (demande d'un service hospitalier).
 */
public class SortieStock {

    private int id;
    private int accessoireId;
    private String accessoireNom;   // Join
    private String accessoireRef;   // Join
    private int serviceId;
    private String serviceNom;      // Join
    private int quantite;
    private String dateSortie;
    private String motif;
    private int utilisateurId;
    private String utilisateurNom;  // Join

    public SortieStock() {}

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAccessoireId() { return accessoireId; }
    public void setAccessoireId(int accessoireId) { this.accessoireId = accessoireId; }

    public String getAccessoireNom() { return accessoireNom; }
    public void setAccessoireNom(String accessoireNom) { this.accessoireNom = accessoireNom; }

    public String getAccessoireRef() { return accessoireRef; }
    public void setAccessoireRef(String accessoireRef) { this.accessoireRef = accessoireRef; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getServiceNom() { return serviceNom; }
    public void setServiceNom(String serviceNom) { this.serviceNom = serviceNom; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public String getDateSortie() { return dateSortie; }
    public void setDateSortie(String dateSortie) { this.dateSortie = dateSortie; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getUtilisateurNom() { return utilisateurNom; }
    public void setUtilisateurNom(String utilisateurNom) { this.utilisateurNom = utilisateurNom; }
}
