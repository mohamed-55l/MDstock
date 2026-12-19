package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des services hospitaliers.
 */
public class ServiceDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<Service> findAll() throws SQLException {
        List<Service> list = new ArrayList<>();
        String sql = "SELECT * FROM services ORDER BY nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Service findById(int id) throws SQLException {
        String sql = "SELECT * FROM services WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public void insert(Service s) throws SQLException {
        String sql = "INSERT INTO services (nom, description) VALUES (?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getDescription());
            ps.executeUpdate();
        }
    }

    public void update(Service s) throws SQLException {
        String sql = "UPDATE services SET nom=?, description=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getDescription());
            ps.setInt(3, s.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM services WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Service mapRow(ResultSet rs) throws SQLException {
        return new Service(rs.getInt("id"), rs.getString("nom"), rs.getString("description"));
    }
}
