package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.SortieStock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des sorties de stock.
 * Vérifie que le stock est suffisant avant d'autoriser la sortie.
 */
public class SortieStockDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private static final String SELECT_BASE = """
        SELECT ss.*, a.nom as acc_nom, a.reference as acc_ref, s.nom as serv_nom,
               u.nom || ' ' || u.prenom as util_nom
        FROM sorties_stock ss
        LEFT JOIN accessoires a ON ss.accessoire_id = a.id
        LEFT JOIN services s ON ss.service_id = s.id
        LEFT JOIN utilisateurs u ON ss.utilisateur_id = u.id
    """;

    public List<SortieStock> findAll() throws SQLException {
        List<SortieStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY ss.date_sortie DESC";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Dernières N sorties (pour tableau de bord) */
    public List<SortieStock> findDernieres(int n) throws SQLException {
        List<SortieStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY ss.date_sortie DESC LIMIT ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, n);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Sorties par période */
    public List<SortieStock> findByPeriode(String dateDebut, String dateFin) throws SQLException {
        List<SortieStock> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE ss.date_sortie BETWEEN ? AND ? ORDER BY ss.date_sortie DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, dateDebut); ps.setString(2, dateFin);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Insère une sortie ET décrémente le stock.
     * Lance une exception si le stock est insuffisant.
     */
    public void insert(SortieStock s) throws SQLException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            // 1. Vérifier le stock disponible
            int stockActuel = getStockActuel(conn, s.getAccessoireId());
            if (stockActuel < s.getQuantite()) {
                throw new SQLException("Stock insuffisant. Disponible: " + stockActuel
                    + ", Demandé: " + s.getQuantite());
            }

            // 2. Insérer la sortie
            String sqlInsert = """
                INSERT INTO sorties_stock (accessoire_id, service_id, quantite, date_sortie, motif, utilisateur_id)
                VALUES (?,?,?,?,?,?)
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, s.getAccessoireId());
                ps.setObject(2, s.getServiceId() > 0 ? s.getServiceId() : null);
                ps.setInt(3, s.getQuantite());
                ps.setString(4, s.getDateSortie());
                ps.setString(5, s.getMotif());
                ps.setObject(6, s.getUtilisateurId() > 0 ? s.getUtilisateurId() : null);
                ps.executeUpdate();
            }

            // 3. Décrémenter le stock
            String sqlUpdate = "UPDATE accessoires SET quantite_actuelle = quantite_actuelle - ? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, s.getQuantite());
                ps.setInt(2, s.getAccessoireId());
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
        String sql = "DELETE FROM sorties_stock WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countTotal() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM sorties_stock")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private int getStockActuel(Connection conn, int accessoireId) throws SQLException {
        String sql = "SELECT quantite_actuelle FROM accessoires WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accessoireId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private SortieStock mapRow(ResultSet rs) throws SQLException {
        SortieStock s = new SortieStock();
        s.setId(rs.getInt("id"));
        s.setAccessoireId(rs.getInt("accessoire_id"));
        s.setAccessoireNom(rs.getString("acc_nom"));
        s.setAccessoireRef(rs.getString("acc_ref"));
        s.setServiceId(rs.getInt("service_id"));
        s.setServiceNom(rs.getString("serv_nom"));
        s.setQuantite(rs.getInt("quantite"));
        s.setDateSortie(rs.getString("date_sortie"));
        s.setMotif(rs.getString("motif"));
        s.setUtilisateurId(rs.getInt("utilisateur_id"));
        s.setUtilisateurNom(rs.getString("util_nom"));
        return s;
    }
}
