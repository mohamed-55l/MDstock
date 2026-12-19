package com.gestionmedicale.service;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.EntreeStockDAO;
import com.gestionmedicale.dao.SortieStockDAO;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.EntreeStock;
import com.gestionmedicale.model.SortieStock;
import com.gestionmedicale.utils.SessionManager;

import java.sql.SQLException;
import java.util.List;

/**
 * Service métier pour la gestion du stock.
 * Orchestre les opérations d'entrée/sortie avec les règles métier.
 */
public class StockService {

    private final AccessoireDAO accessoireDAO;
    private final EntreeStockDAO entreeStockDAO;
    private final SortieStockDAO sortieStockDAO;

    public StockService() {
        this.accessoireDAO = new AccessoireDAO();
        this.entreeStockDAO = new EntreeStockDAO();
        this.sortieStockDAO = new SortieStockDAO();
    }

    /**
     * Enregistre une entrée de stock avec les règles métier.
     * Le stock est augmenté automatiquement.
     */
    public void enregistrerEntree(EntreeStock entree) throws SQLException {
        if (!SessionManager.getInstance().peutModifier()) {
            throw new SecurityException("Permission insuffisante pour enregistrer une entrée");
        }
        if (entree.getQuantite() <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }
        entree.setUtilisateurId(SessionManager.getInstance().getUtilisateurConnecte().getId());
        entreeStockDAO.insert(entree);
    }

    /**
     * Enregistre une sortie de stock avec vérification du stock disponible.
     * Lance une exception si stock insuffisant.
     */
    public void enregistrerSortie(SortieStock sortie) throws SQLException {
        if (!SessionManager.getInstance().peutModifier()) {
            throw new SecurityException("Permission insuffisante pour enregistrer une sortie");
        }
        if (sortie.getQuantite() <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0");
        }
        sortie.setUtilisateurId(SessionManager.getInstance().getUtilisateurConnecte().getId());
        sortieStockDAO.insert(sortie); // La vérification se fait dans le DAO (transactionnel)
    }

    /** Retourne les accessoires en rupture */
    public List<Accessoire> getAccessoiresEnRupture() throws SQLException {
        return accessoireDAO.findEnRupture();
    }

    /** Retourne les accessoires avec stock faible */
    public List<Accessoire> getAccessoiresStockFaible() throws SQLException {
        return accessoireDAO.findStockFaible();
    }

    /** Retourne les accessoires expirés */
    public List<Accessoire> getAccessoiresExpires() throws SQLException {
        return accessoireDAO.findExpires();
    }

    /** Retourne les accessoires bientôt expirés */
    public List<Accessoire> getAccessoiresBientotExpires() throws SQLException {
        return accessoireDAO.findBientotExpires();
    }

    /** Nombre total d'alertes actives */
    public int getNombreAlertes() throws SQLException {
        return accessoireDAO.countEnRupture()
             + accessoireDAO.countStockFaible()
             + accessoireDAO.countExpires();
    }

    public AccessoireDAO getAccessoireDAO() { return accessoireDAO; }
    public EntreeStockDAO getEntreeStockDAO() { return entreeStockDAO; }
    public SortieStockDAO getSortieStockDAO() { return sortieStockDAO; }
}
