package com.gestionmedicale.dao;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.model.Accessoire;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des accessoires médicaux.
 * Inclut toutes les opérations CRUD + recherche + filtrage + statistiques.
 */
public class AccessoireDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    /** Requête SQL de base avec jointure catégorie */
    private static final String SELECT_BASE = """
        SELECT a.*, c.nom as categorie_nom
        FROM accessoires a
        LEFT JOIN categories c ON a.categorie_id = c.id
    """;

    public List<Accessoire> findAll() throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(SELECT_BASE + " ORDER BY a.nom")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Accessoire findById(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE a.id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Recherche instantanée sur nom, référence, catégorie */
    public List<Accessoire> rechercher(String terme) throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String sql = SELECT_BASE + """
             WHERE a.nom LIKE ? OR a.reference LIKE ? OR c.nom LIKE ? OR a.marque LIKE ?
             ORDER BY a.nom
        """;
        String q = "%" + terme + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, q); ps.setString(2, q);
            ps.setString(3, q); ps.setString(4, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Filtrer par catégorie */
    public List<Accessoire> findByCategorie(int categorieId) throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE a.categorie_id=? ORDER BY a.nom";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Accessoires en rupture de stock (quantité = 0) */
    public List<Accessoire> findEnRupture() throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE a.quantite_actuelle = 0 ORDER BY a.nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Accessoires avec stock faible (< quantité minimale) */
    public List<Accessoire> findStockFaible() throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE a.quantite_actuelle > 0 AND a.quantite_actuelle <= a.quantite_minimale ORDER BY a.nom";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Accessoires expirés */
    public List<Accessoire> findExpires() throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String today = LocalDate.now().toString();
        String sql = SELECT_BASE + " WHERE a.date_expiration IS NOT NULL AND a.date_expiration < ? ORDER BY a.date_expiration";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Accessoires expirant dans les 30 jours */
    public List<Accessoire> findBientotExpires() throws SQLException {
        List<Accessoire> list = new ArrayList<>();
        String today = LocalDate.now().toString();
        String dans30j = LocalDate.now().plusDays(30).toString();
        String sql = SELECT_BASE + " WHERE a.date_expiration IS NOT NULL AND a.date_expiration >= ? AND a.date_expiration <= ? ORDER BY a.date_expiration";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, today); ps.setString(2, dans30j);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Insère un nouvel accessoire et retourne l'ID généré */
    public int insert(Accessoire a) throws SQLException {
        String sql = """
            INSERT INTO accessoires (reference, nom, categorie_id, marque, description,
                quantite_actuelle, quantite_minimale, prix_unitaire, date_expiration,
                emplacement, code_barres, photo_path)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getReference());
            ps.setString(2, a.getNom());
            ps.setObject(3, a.getCategorieId() > 0 ? a.getCategorieId() : null);
            ps.setString(4, a.getMarque());
            ps.setString(5, a.getDescription());
            ps.setInt(6, a.getQuantiteActuelle());
            ps.setInt(7, a.getQuantiteMinimale());
            ps.setDouble(8, a.getPrixUnitaire());
            ps.setString(9, a.getDateExpiration() != null ? a.getDateExpiration().toString() : null);
            ps.setString(10, a.getEmplacement());
            ps.setString(11, a.getCodeBarres());
            ps.setString(12, a.getPhotoPath());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        }
        return -1;
    }

    /** Met à jour un accessoire */
    public void update(Accessoire a) throws SQLException {
        String sql = """
            UPDATE accessoires SET reference=?, nom=?, categorie_id=?, marque=?, description=?,
                quantite_actuelle=?, quantite_minimale=?, prix_unitaire=?, date_expiration=?,
                emplacement=?, code_barres=?, photo_path=?
            WHERE id=?
        """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, a.getReference());
            ps.setString(2, a.getNom());
            ps.setObject(3, a.getCategorieId() > 0 ? a.getCategorieId() : null);
            ps.setString(4, a.getMarque());
            ps.setString(5, a.getDescription());
            ps.setInt(6, a.getQuantiteActuelle());
            ps.setInt(7, a.getQuantiteMinimale());
            ps.setDouble(8, a.getPrixUnitaire());
            ps.setString(9, a.getDateExpiration() != null ? a.getDateExpiration().toString() : null);
            ps.setString(10, a.getEmplacement());
            ps.setString(11, a.getCodeBarres());
            ps.setString(12, a.getPhotoPath());
            ps.setInt(13, a.getId());
            ps.executeUpdate();
        }
    }

    /** Met à jour uniquement la quantité en stock */
    public void updateQuantite(int id, int nouvelleQuantite) throws SQLException {
        String sql = "UPDATE accessoires SET quantite_actuelle=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, nouvelleQuantite);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM accessoires WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ---- Statistiques pour le tableau de bord ----

    public int countTotal() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM accessoires")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countEnRupture() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM accessoires WHERE quantite_actuelle = 0")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countStockFaible() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM accessoires WHERE quantite_actuelle > 0 AND quantite_actuelle <= quantite_minimale")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countExpires() throws SQLException {
        String sql = "SELECT COUNT(*) FROM accessoires WHERE date_expiration IS NOT NULL AND date_expiration < ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int sumQuantiteTotale() throws SQLException {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(quantite_actuelle),0) FROM accessoires")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Top N accessoires par quantité (pour BarChart) */
    public List<Object[]> topAccessoiresParQuantite(int n) throws SQLException {
        List<Object[]> result = new ArrayList<>();
        String sql = "SELECT nom, quantite_actuelle FROM accessoires ORDER BY quantite_actuelle DESC LIMIT ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, n);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(new Object[]{rs.getString("nom"), rs.getInt("quantite_actuelle")});
        }
        return result;
    }

    private Accessoire mapRow(ResultSet rs) throws SQLException {
        Accessoire a = new Accessoire();
        a.setId(rs.getInt("id"));
        a.setReference(rs.getString("reference"));
        a.setNom(rs.getString("nom"));
        a.setCategorieId(rs.getInt("categorie_id"));
        a.setCategorieNom(rs.getString("categorie_nom"));
        a.setMarque(rs.getString("marque"));
        a.setDescription(rs.getString("description"));
        a.setQuantiteActuelle(rs.getInt("quantite_actuelle"));
        a.setQuantiteMinimale(rs.getInt("quantite_minimale"));
        a.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        String dateExp = rs.getString("date_expiration");
        if (dateExp != null && !dateExp.isBlank()) a.setDateExpiration(LocalDate.parse(dateExp));
        a.setEmplacement(rs.getString("emplacement"));
        a.setCodeBarres(rs.getString("code_barres"));
        a.setPhotoPath(rs.getString("photo_path"));
        a.setDateCreation(rs.getString("date_creation"));
        return a;
    }
}
