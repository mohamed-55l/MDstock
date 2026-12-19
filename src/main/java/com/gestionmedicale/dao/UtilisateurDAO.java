package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des utilisateurs en base SQLite.
 */
public class UtilisateurDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    /** Authentification : cherche un utilisateur par email + mot de passe hashé */
    public Utilisateur authentifier(String email, String motDePasseHash) throws SQLException {
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND mot_de_passe = ? AND actif = 1";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasseHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Retourne tous les utilisateurs */
    public List<Utilisateur> findAll() throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Cherche par ID */
    public Utilisateur findById(int id) throws SQLException {
        String sql = "SELECT * FROM utilisateurs WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Crée un nouvel utilisateur */
    public void insert(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role, actif) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getMotDePasse());
            ps.setString(5, u.getRole().name());
            ps.setInt(6, u.isActif() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    /** Met à jour un utilisateur */
    public void update(Utilisateur u) throws SQLException {
        String sql = "UPDATE utilisateurs SET nom=?, prenom=?, email=?, role=?, actif=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole().name());
            ps.setInt(5, u.isActif() ? 1 : 0);
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    /** Met à jour le mot de passe */
    public void updateMotDePasse(int id, String nouveauHash) throws SQLException {
        String sql = "UPDATE utilisateurs SET mot_de_passe=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, nouveauHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Supprime un utilisateur */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Vérifie si un email existe déjà */
    public boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE email=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Utilisateur.Role.valueOf(rs.getString("role")));
        u.setActif(rs.getInt("actif") == 1);
        u.setDateCreation(rs.getString("date_creation"));
        return u;
    }
}
