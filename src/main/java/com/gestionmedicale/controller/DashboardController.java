package com.gestionmedicale.controller;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.EntreeStockDAO;
import com.gestionmedicale.dao.SortieStockDAO;
import com.gestionmedicale.model.EntreeStock;
import com.gestionmedicale.model.SortieStock;
import com.gestionmedicale.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;

/**
 * Contrôleur du tableau de bord.
 * Affiche les KPI, graphiques et derniers mouvements de stock.
 */
public class DashboardController {

    @FXML private Label subtitleLabel;

    // KPI Labels
    @FXML private Label kpiTotalAccessoires;
    @FXML private Label kpiQuantiteTotale;
    @FXML private Label kpiRuptures;
    @FXML private Label kpiStockFaible;
    @FXML private Label kpiExpires;
    @FXML private Label kpiBientotExpires;

    // Graphiques
    @FXML private BarChart<String, Number> barChart;
    @FXML private PieChart pieChart;

    // Tableaux derniers mouvements
    @FXML private TableView<EntreeStock> tableEntrees;
    @FXML private TableColumn<EntreeStock, String> colEntreeAcc;
    @FXML private TableColumn<EntreeStock, String> colEntreeFourn;
    @FXML private TableColumn<EntreeStock, Integer> colEntreeQte;
    @FXML private TableColumn<EntreeStock, String> colEntreeDate;

    @FXML private TableView<SortieStock> tableSorties;
    @FXML private TableColumn<SortieStock, String> colSortieAcc;
    @FXML private TableColumn<SortieStock, String> colSortieService;
    @FXML private TableColumn<SortieStock, Integer> colSortieQte;
    @FXML private TableColumn<SortieStock, String> colSortieDate;

    private final AccessoireDAO accessoireDAO = new AccessoireDAO();
    private final EntreeStockDAO entreeStockDAO = new EntreeStockDAO();
    private final SortieStockDAO sortieStockDAO = new SortieStockDAO();
    private final com.gestionmedicale.dao.CategorieDAO categorieDAO = new com.gestionmedicale.dao.CategorieDAO();

    @FXML
    public void initialize() {
        configurerColonnesEntrees();
        configurerColonnesSorties();
        chargerDonnees();
    }

    private void configurerColonnesEntrees() {
        colEntreeAcc.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getAccessoireNom()));
        colEntreeFourn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getFournisseurNom() != null ? data.getValue().getFournisseurNom() : "-"));
        colEntreeQte.setCellValueFactory(data ->
            new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantite()));
        colEntreeDate.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                DateUtils.formatDateSQLite(data.getValue().getDateEntree())));
    }

    private void configurerColonnesSorties() {
        colSortieAcc.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getAccessoireNom()));
        colSortieService.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getServiceNom() != null ? data.getValue().getServiceNom() : "-"));
        colSortieQte.setCellValueFactory(data ->
            new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantite()));
        colSortieDate.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                DateUtils.formatDateSQLite(data.getValue().getDateSortie())));
    }

    private void chargerDonnees() {
        new Thread(() -> {
            try {
                int totalAcc = accessoireDAO.countTotal();
                int qteTotal = accessoireDAO.sumQuantiteTotale();
                int ruptures = accessoireDAO.countEnRupture();
                int faibles  = accessoireDAO.countStockFaible();
                int expires  = accessoireDAO.countExpires();
                int bientot  = accessoireDAO.findBientotExpires().size();

                var topAcc     = accessoireDAO.topAccessoiresParQuantite(7);
                var catPie     = categorieDAO.countParCategorie();
                var derEntrees = entreeStockDAO.findDernieres(8);
                var derSorties = sortieStockDAO.findDernieres(8);

                javafx.application.Platform.runLater(() -> {
                    // KPI
                    animerLabel(kpiTotalAccessoires, totalAcc);
                    animerLabel(kpiQuantiteTotale, qteTotal);
                    animerLabel(kpiRuptures, ruptures);
                    animerLabel(kpiStockFaible, faibles);
                    animerLabel(kpiExpires, expires);
                    animerLabel(kpiBientotExpires, bientot);

                    // BarChart
                    String[] barColors = {
                        "#14b8a6", "#2563eb", "#8b5cf6",
                        "#06b6d4", "#10b981", "#f59e0b", "#ec4899"
                    };
                    XYChart.Series<String, Number> series = new XYChart.Series<>();
                    series.setName("Quantité en stock");
                    for (Object[] row : topAcc) {
                        String name = ((String) row[0]);
                        if (name.length() > 15) name = name.substring(0, 15) + "…";
                        series.getData().add(new XYChart.Data<>(name, (Integer) row[1]));
                    }
                    barChart.getData().clear();
                    barChart.getData().add(series);
                    barChart.setLegendVisible(false);
                    barChart.setAnimated(false);

                    // Appliquer les couleurs directement sur les noeuds de barres
                    javafx.application.Platform.runLater(() -> {
                        int[] idx = {0};
                        for (XYChart.Data<String, Number> data : series.getData()) {
                            if (data.getNode() != null) {
                                String color = barColors[idx[0] % barColors.length];
                                data.getNode().setStyle(
                                    "-fx-bar-fill: " + color + ";" +
                                    "-fx-background-color: " + color + ";" +
                                    "-fx-background-radius: 4 4 0 0;"
                                );
                            }
                            idx[0]++;
                        }
                    });

                    // PieChart
                    pieChart.getData().clear();
                    for (Object[] row : catPie) {
                        if ((Integer) row[1] > 0) {
                            pieChart.getData().add(new PieChart.Data((String) row[0], (Integer) row[1]));
                        }
                    }

                    // Tables
                    tableEntrees.setItems(FXCollections.observableArrayList(derEntrees));
                    tableSorties.setItems(FXCollections.observableArrayList(derSorties));
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /** Animation comptage de 0 vers la valeur cible */
    private void animerLabel(Label label, int valeurCible) {
        javafx.animation.Timeline tl = new javafx.animation.Timeline();
        int dureeMs = 800;
        int frames  = 20;
        for (int i = 1; i <= frames; i++) {
            int val = (int) Math.round((double) valeurCible * i / frames);
            int time = dureeMs * i / frames;
            tl.getKeyFrames().add(new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(time),
                e -> label.setText(String.valueOf(val))
            ));
        }
        tl.play();
    }
}
