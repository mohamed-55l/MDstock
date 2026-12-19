package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des catégories d'accessoires médicaux.
 */
public class CategorieDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Categorie findById(int id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public void insert(Categorie c) throws SQLException {
        String sql = "INSERT INTO categories (nom, description) VALUES (?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getDescription());
            ps.executeUpdate();
        }
    }

    public void update(Categorie c) throws SQLException {
        String sql = "UPDATE categories SET nom=?, description=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getDescription());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Nombre d'accessoires par catégorie (pour graphique) */
    public List<Object[]> countParCategorie() throws SQLException {
        List<Object[]> result = new ArrayList<>();
        String sql = """
            SELECT c.nom, COUNT(a.id) as total
            FROM categories c
            LEFT JOIN accessoires a ON a.categorie_id = c.id
            GROUP BY c.id
            ORDER BY total DESC
        """;
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new Object[]{rs.getString("nom"), rs.getInt("total")});
            }
        }
        return result;
    }

    private Categorie mapRow(ResultSet rs) throws SQLException {
        return new Categorie(rs.getInt("id"), rs.getString("nom"), rs.getString("description"));
    }
}
