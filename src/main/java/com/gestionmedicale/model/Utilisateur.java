package com.gestionmedicale.model;

/**
 * Modèle représentant un utilisateur de l'application.
 */
public class Utilisateur {

    public enum Role { ADMIN, MAGASINIER, CONSULTATION }

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private Role role;
    private boolean actif;
    private String dateCreation;

    public Utilisateur() {}

    public Utilisateur(int id, String nom, String prenom, String email,
                       String motDePasse, Role role, boolean actif, String dateCreation) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.actif = actif;
        this.dateCreation = dateCreation;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    public String getNomComplet() { return prenom + " " + nom; }

    public String getRoleDisplay() {
        return switch (role) {
            case ADMIN -> "Administrateur";
            case MAGASINIER -> "Magasinier";
            case CONSULTATION -> "Consultation";
        };
    }

    /** Vérifie si l'utilisateur a le droit d'écriture */
    public boolean peutModifier() {
        return role == Role.ADMIN || role == Role.MAGASINIER;
    }

    /** Vérifie si l'utilisateur est administrateur */
    public boolean estAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + getRoleDisplay() + ")";
    }
}
