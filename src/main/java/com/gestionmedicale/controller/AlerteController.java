package com.gestionmedicale.controller;

import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.service.StockService;
import com.gestionmedicale.utils.DateUtils;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Contrôleur de gestion des alertes de stock (Rupture, Stock faible, Expiré, Bientôt expiré).
 */
public class AlerteController {

    @FXML private Label totalAlertesLabel;
    @FXML private Label lblCountRupture;
    @FXML private Label lblCountFaible;
    @FXML private Label lblCountExpire;
    @FXML private Label lblCountBientot;

    // Tables
    @FXML private TableView<Accessoire> tableRuptures;
    @FXML private TableColumn<Accessoire, String> colRuptureRef;
    @FXML private TableColumn<Accessoire, String> colRuptureNom;
    @FXML private TableColumn<Accessoire, String> colRuptureCategorie;
    @FXML private TableColumn<Accessoire, Integer> colRuptureQteMin;

    @FXML private TableView<Accessoire> tableFaibles;
    @FXML private TableColumn<Accessoire, String> colFaibleRef;
    @FXML private TableColumn<Accessoire, String> colFaibleNom;
    @FXML private TableColumn<Accessoire, Integer> colFaibleQteAct;
    @FXML private TableColumn<Accessoire, Integer> colFaibleQteMin;

    @FXML private TableView<Accessoire> tableExpires;
    @FXML private TableColumn<Accessoire, String> colExpireRef;
    @FXML private TableColumn<Accessoire, String> colExpireNom;
    @FXML private TableColumn<Accessoire, String> colExpireDate;
    @FXML private TableColumn<Accessoire, Integer> colExpireQte;

    @FXML private TableView<Accessoire> tableBientotExpires;
    @FXML private TableColumn<Accessoire, String> colBientotRef;
    @FXML private TableColumn<Accessoire, String> colBientotNom;
    @FXML private TableColumn<Accessoire, String> colBientotDate;
    @FXML private TableColumn<Accessoire, String> colBientotJours;

    private final StockService stockService = new StockService();

    @FXML
    public void initialize() {
        configurerTables();
        chargerAlertes();
    }

    private void configurerTables() {
        // Ruptures
        colRuptureRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colRuptureNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colRuptureCategorie.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCategorieNom() != null ? d.getValue().getCategorieNom() : "-"));
        colRuptureQteMin.setCellValueFactory(new PropertyValueFactory<>("quantiteMinimale"));

        // Faibles
        colFaibleRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colFaibleNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colFaibleQteAct.setCellValueFactory(new PropertyValueFactory<>("quantiteActuelle"));
        colFaibleQteMin.setCellValueFactory(new PropertyValueFactory<>("quantiteMinimale"));

        // Expirés
        colExpireRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colExpireNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colExpireDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateExpiration() != null ? DateUtils.formatDate(d.getValue().getDateExpiration()) : "-"));
        colExpireQte.setCellValueFactory(new PropertyValueFactory<>("quantiteActuelle"));

        // Bientôt expirés
        colBientotRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colBientotNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colBientotDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateExpiration() != null ? DateUtils.formatDate(d.getValue().getDateExpiration()) : "-"));
        colBientotJours.setCellValueFactory(d -> {
            if (d.getValue().getDateExpiration() == null) return new SimpleStringProperty("-");
            long jours = ChronoUnit.DAYS.between(LocalDate.now(), d.getValue().getDateExpiration());
            return new SimpleStringProperty(jours + " jour(s)");
        });
    }

    private void chargerAlertes() {
        new Thread(() -> {
            try {
                List<Accessoire> ruptures = stockService.getAccessoiresEnRupture();
                List<Accessoire> faibles = stockService.getAccessoiresStockFaible();
                List<Accessoire> expires = stockService.getAccessoiresExpires();
                List<Accessoire> bientot = stockService.getAccessoiresBientotExpires();

                int total = ruptures.size() + faibles.size() + expires.size() + bientot.size();

                javafx.application.Platform.runLater(() -> {
                    totalAlertesLabel.setText(total + " alerte(s) nécessitant votre attention");
                    lblCountRupture.setText(ruptures.size() + " article(s)");
                    lblCountFaible.setText(faibles.size() + " article(s)");
                    lblCountExpire.setText(expires.size() + " article(s)");
                    lblCountBientot.setText(bientot.size() + " article(s)");

                    tableRuptures.setItems(FXCollections.observableArrayList(ruptures));
                    tableFaibles.setItems(FXCollections.observableArrayList(faibles));
                    tableExpires.setItems(FXCollections.observableArrayList(expires));
                    tableBientotExpires.setItems(FXCollections.observableArrayList(bientot));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
