package com.gestionmedicale.service;

import com.gestionmedicale.dao.UtilisateurDAO;
import com.gestionmedicale.model.Utilisateur;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;

import java.sql.SQLException;

/**
 * Service d'authentification.
 * Gère la connexion, la déconnexion et la validation des identifiants.
 */
public class AuthService {

    private final UtilisateurDAO utilisateurDAO;

    public AuthService() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    /**
     * Tente d'authentifier un utilisateur.
     * @param email    l'email de l'utilisateur
     * @param motDePasse le mot de passe en clair
     * @return l'utilisateur connecté ou null si échec
     */
    public Utilisateur connecter(String email, String motDePasse) throws SQLException {
        if (ValidationUtils.isBlank(email) || ValidationUtils.isBlank(motDePasse)) {
            return null;
        }
        String hash = ValidationUtils.hashSHA256(motDePasse);
        Utilisateur u = utilisateurDAO.authentifier(email.trim().toLowerCase(), hash);
        if (u != null) {
            SessionManager.getInstance().connecter(u);
        }
        return u;
    }

    /** Déconnecte l'utilisateur courant */
    public void deconnecter() {
        SessionManager.getInstance().deconnecter();
    }

    /** Vérifie si l'utilisateur courant est admin */
    public boolean estAdmin() {
        return SessionManager.getInstance().estAdmin();
    }

    /** Crée un nouvel utilisateur (admin seulement) */
    public void creerUtilisateur(String nom, String prenom, String email,
                                  String motDePasse, Utilisateur.Role role) throws SQLException {
        if (!estAdmin()) throw new SecurityException("Action réservée à l'administrateur");
        if (utilisateurDAO.emailExiste(email)) throw new IllegalArgumentException("Cet email est déjà utilisé");

        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email.trim().toLowerCase());
        u.setMotDePasse(ValidationUtils.hashSHA256(motDePasse));
        u.setRole(role);
        u.setActif(true);
        utilisateurDAO.insert(u);
    }
}
