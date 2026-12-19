package com.gestionmedicale.controller;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.EntreeStockDAO;
import com.gestionmedicale.dao.SortieStockDAO;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.EntreeStock;
import com.gestionmedicale.model.SortieStock;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.ExportUtils;
import com.gestionmedicale.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Contrôleur pour la génération et l'exportation des rapports (PDF & Excel).
 */
public class RapportController {

    @FXML private DatePicker entreeDebut;
    @FXML private DatePicker entreeFin;
    @FXML private DatePicker sortieDebut;
    @FXML private DatePicker sortieFin;

    private final AccessoireDAO accessoireDAO = new AccessoireDAO();
    private final EntreeStockDAO entreeDAO = new EntreeStockDAO();
    private final SortieStockDAO sortieDAO = new SortieStockDAO();

    // --- INVENTAIRE ---
    @FXML
    private void handleInventairePDF() {
        exporter(() -> accessoireDAO.findAll(), (list, path) ->
                ExportUtils.exportInventairePDF(list, path, SessionManager.getInstance().getNomEtablissement()), "inventaire.pdf", "PDF");
    }

    @FXML
    private void handleInventaireExcel() {
        exporter(() -> accessoireDAO.findAll(), (list, path) ->
                ExportUtils.exportInventaireExcel(list, path), "inventaire.xlsx", "Excel");
    }

    // --- ENTRÉES ---
    @FXML
    private void handleEntreesPDF() {
        String debut = entreeDebut.getValue() != null ? entreeDebut.getValue().toString() : "1970-01-01";
        String fin = entreeFin.getValue() != null ? entreeFin.getValue().toString() + " 23:59:59" : "2099-12-31";
        exporter(() -> entreeDAO.findByPeriode(debut, fin), (list, path) ->
                ExportUtils.exportEntreesPDF(list, path, SessionManager.getInstance().getNomEtablissement()), "entrees_stock.pdf", "PDF");
    }

    @FXML
    private void handleEntreesExcel() {
        String debut = entreeDebut.getValue() != null ? entreeDebut.getValue().toString() : "1970-01-01";
        String fin = entreeFin.getValue() != null ? entreeFin.getValue().toString() + " 23:59:59" : "2099-12-31";
        exporter(() -> entreeDAO.findByPeriode(debut, fin), (list, path) ->
                ExportUtils.exportEntreesExcel(list, path), "entrees_stock.xlsx", "Excel");
    }

    // --- SORTIES ---
    @FXML
    private void handleSortiesPDF() {
        String debut = sortieDebut.getValue() != null ? sortieDebut.getValue().toString() : "1970-01-01";
        String fin = sortieFin.getValue() != null ? sortieFin.getValue().toString() + " 23:59:59" : "2099-12-31";
        exporter(() -> sortieDAO.findByPeriode(debut, fin), (list, path) ->
                ExportUtils.exportSortiesPDF(list, path, SessionManager.getInstance().getNomEtablissement()), "sorties_stock.pdf", "PDF");
    }

    @FXML
    private void handleSortiesExcel() {
        String debut = sortieDebut.getValue() != null ? sortieDebut.getValue().toString() : "1970-01-01";
        String fin = sortieFin.getValue() != null ? sortieFin.getValue().toString() + " 23:59:59" : "2099-12-31";
        exporter(() -> sortieDAO.findByPeriode(debut, fin), (list, path) ->
                ExportUtils.exportSortiesExcel(list, path), "sorties_stock.xlsx", "Excel");
    }

    // --- RUPTURES ---
    @FXML
    private void handleRupturePDF() {
        exporter(() -> accessoireDAO.findEnRupture(), (list, path) ->
                ExportUtils.exportInventairePDF(list, path, SessionManager.getInstance().getNomEtablissement()), "produits_rupture.pdf", "PDF");
    }

    @FXML
    private void handleRuptureExcel() {
        exporter(() -> accessoireDAO.findEnRupture(), (list, path) ->
                ExportUtils.exportInventaireExcel(list, path), "produits_rupture.xlsx", "Excel");
    }

    // --- EXPIRÉS ---
    @FXML
    private void handleExpiresPDF() {
        exporter(() -> accessoireDAO.findExpires(), (list, path) ->
                ExportUtils.exportInventairePDF(list, path, SessionManager.getInstance().getNomEtablissement()), "produits_expires.pdf", "PDF");
    }

    @FXML
    private void handleExpiresExcel() {
        exporter(() -> accessoireDAO.findExpires(), (list, path) ->
                ExportUtils.exportInventaireExcel(list, path), "produits_expires.xlsx", "Excel");
    }

    // Functional interfaces helper
    @FunctionalInterface private interface DataFetcher<T> { List<T> fetch() throws Exception; }
    @FunctionalInterface private interface Exporter<T> { void export(List<T> data, String path) throws Exception; }

    private <T> void exporter(DataFetcher<T> fetcher, Exporter<T> exporter, String defaultFileName, String typeStr) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Enregistrer le rapport " + typeStr);
        fc.setInitialFileName(defaultFileName);
        String ext = defaultFileName.substring(defaultFileName.lastIndexOf('.'));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier " + typeStr, "*" + ext));

        File file = fc.showSaveDialog(entreeDebut != null ? entreeDebut.getScene().getWindow() : null);
        if (file != null) {
            try {
                List<T> data = fetcher.fetch();
                if (data.isEmpty()) {
                    AlerteUtils.afficherAvertissement("Attention", "Aucune donnée trouvée pour générer ce rapport.");
                    return;
                }
                exporter.export(data, file.getAbsolutePath());
                AlerteUtils.afficherInfo("Succès", "Le rapport " + typeStr + " a été généré avec succès :\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
                AlerteUtils.afficherErreur("Erreur d'exportation", ex.getMessage());
            }
        }
    }
}
