package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Fournisseur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des fournisseurs.
 */
public class FournisseurDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Fournisseur> findAll() throws SQLException {
        List<Fournisseur> list = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs ORDER BY nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Fournisseur findById(int id) throws SQLException {
        String sql = "SELECT * FROM fournisseurs WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public void insert(Fournisseur f) throws SQLException {
        String sql = "INSERT INTO fournisseurs (nom, telephone, email, adresse, responsable) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.setString(5, f.getResponsable());
            ps.executeUpdate();
        }
    }

    public void update(Fournisseur f) throws SQLException {
        String sql = "UPDATE fournisseurs SET nom=?, telephone=?, email=?, adresse=?, responsable=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getAdresse());
            ps.setString(5, f.getResponsable());
            ps.setInt(6, f.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM fournisseurs WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Fournisseur> rechercher(String terme) throws SQLException {
        List<Fournisseur> list = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom";
        String q = "%" + terme + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Fournisseur mapRow(ResultSet rs) throws SQLException {
        return new Fournisseur(
            rs.getInt("id"), rs.getString("nom"), rs.getString("telephone"),
            rs.getString("email"), rs.getString("adresse"), rs.getString("responsable")
        );
    }
}
