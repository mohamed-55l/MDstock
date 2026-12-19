package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.EntreeStock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des entrées de stock.
 * Chaque insertion doit être accompagnée de la mise à jour du stock.
 */
public class EntreeStockDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private static final String SELECT_BASE = """
        SELECT es.*, a.nom as acc_nom, a.reference as acc_ref, f.nom as fourn_nom,
               u.nom || ' ' || u.prenom as util_nom
        FROM entrees_stock es
        LEFT JOIN accessoires a ON es.accessoire_id = a.id
        LEFT JOIN fournisseurs f ON es.fournisseur_id = f.id
        LEFT JOIN utilisateurs u ON es.utilisateur_id = u.id
    """;

    public List<EntreeStock> findAll() throws SQLException {
        List<EntreeStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY es.date_entree DESC";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Dernières N entrées (pour tableau de bord) */
    public List<EntreeStock> findDernieres(int n) throws SQLException {
        List<EntreeStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY es.date_entree DESC LIMIT ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, n);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Entrées par période */
    public List<EntreeStock> findByPeriode(String dateDebut, String dateFin) throws SQLException {
        List<EntreeStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE es.date_entree BETWEEN ? AND ? ORDER BY es.date_entree DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, dateDebut); ps.setString(2, dateFin);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Insère une entrée ET met à jour le stock de l'accessoire */
    public void insert(EntreeStock e) throws SQLException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            // 1. Insérer l'entrée
            String sqlInsert = """
                INSERT INTO entrees_stock (accessoire_id, fournisseur_id, quantite, prix, date_entree, observation, utilisateur_id)
                VALUES (?,?,?,?,?,?,?)
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, e.getAccessoireId());
                ps.setObject(2, e.getFournisseurId() > 0 ? e.getFournisseurId() : null);
                ps.setInt(3, e.getQuantite());
                ps.setDouble(4, e.getPrix());
                ps.setString(5, e.getDateEntree());
                ps.setString(6, e.getObservation());
                ps.setObject(7, e.getUtilisateurId() > 0 ? e.getUtilisateurId() : null);
                ps.executeUpdate();
            }
            // 2. Mettre à jour le stock
            String sqlUpdate = "UPDATE accessoires SET quantite_actuelle = quantite_actuelle + ? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, e.getQuantite());
                ps.setInt(2, e.getAccessoireId());
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM entrees_stock WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countTotal() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM entrees_stock")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private EntreeStock mapRow(ResultSet rs) throws SQLException {
        EntreeStock e = new EntreeStock();
        e.setId(rs.getInt("id"));
        e.setAccessoireId(rs.getInt("accessoire_id"));
        e.setAccessoireNom(rs.getString("acc_nom"));
        e.setAccessoireRef(rs.getString("acc_ref"));
        e.setFournisseurId(rs.getInt("fournisseur_id"));
        e.setFournisseurNom(rs.getString("fourn_nom"));
        e.setQuantite(rs.getInt("quantite"));
        e.setPrix(rs.getDouble("prix"));
        e.setDateEntree(rs.getString("date_entree"));
        e.setObservation(rs.getString("observation"));
        e.setUtilisateurId(rs.getInt("utilisateur_id"));
        e.setUtilisateurNom(rs.getString("util_nom"));
        return e;
    }
}
