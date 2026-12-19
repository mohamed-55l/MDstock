package com.gestionmedicale.utils;

import com.gestionmedicale.model.Utilisateur;

/**
 * Singleton gérant la session utilisateur connecté.
 * Donne accès à l'utilisateur courant depuis n'importe quel contrôleur.
 */
public class SessionManager {

    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;

    // Paramètres de l'établissement (chargés depuis les paramètres)
    private String nomEtablissement = "Établissement Médical";
    private String devise = "MAD";

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void connecter(Utilisateur u) {
        this.utilisateurConnecte = u;
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public boolean peutModifier() {
        return estConnecte() && utilisateurConnecte.peutModifier();
    }

    public boolean estAdmin() {
        return estConnecte() && utilisateurConnecte.estAdmin();
    }

    public String getNomEtablissement() { return nomEtablissement; }
    public void setNomEtablissement(String nom) { this.nomEtablissement = nom; }

    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }
}
