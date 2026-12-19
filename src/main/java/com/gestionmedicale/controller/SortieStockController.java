package com.gestionmedicale.controller;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.ServiceDAO;
import com.gestionmedicale.dao.SortieStockDAO;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.Service;
import com.gestionmedicale.model.SortieStock;
import com.gestionmedicale.service.StockService;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.DateUtils;
import com.gestionmedicale.utils.ExportUtils;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des sorties de stock.
 */
public class SortieStockController {

    @FXML private Label countLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;

    @FXML private TableView<SortieStock> tableSorties;
    @FXML private TableColumn<SortieStock, Integer> colId;
    @FXML private TableColumn<SortieStock, String> colAccessoire;
    @FXML private TableColumn<SortieStock, String> colService;
    @FXML private TableColumn<SortieStock, Integer> colQuantite;
    @FXML private TableColumn<SortieStock, String> colDate;
    @FXML private TableColumn<SortieStock, String> colMotif;
    @FXML private TableColumn<SortieStock, String> colUtilisateur;
    @FXML private TableColumn<SortieStock, Void> colActions;

    private final StockService stockService = new StockService();
    private final SortieStockDAO sortieDAO = new SortieStockDAO();
    private final AccessoireDAO accessoireDAO = new AccessoireDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();

    private ObservableList<SortieStock> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().peutModifier());
        configurerColonnes();
        chargerSorties();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAccessoire.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccessoireNom()));
        colService.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getServiceNom() != null ? d.getValue().getServiceNom() : "-"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(DateUtils.formatDateSQLite(d.getValue().getDateSortie())));
        colMotif.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMotif() != null ? d.getValue().getMotif() : "-"));
        colUtilisateur.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getUtilisateurNom() != null ? d.getValue().getUtilisateurNom() : "-"));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnDel = new Button("🗑️");
            {
                btnDel.getStyleClass().add("btn-icon-danger");
                
                btnDel.setOnAction(e -> handleSupprimer(getTableRow().getItem()));
                btnDel.setDisable(!SessionManager.getInstance().estAdmin());
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btnDel);
            }
        });
    }

    private void chargerSorties() {
        new Thread(() -> {
            try {
                List<SortieStock> list = sortieDAO.findAll();
                javafx.application.Platform.runLater(() -> {
                    masterList = FXCollections.observableArrayList(list);
                    tableSorties.setItems(masterList);
                    countLabel.setText(list.size() + " sortie(s) de stock enregistrée(s)");
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void handleRecherche() {
        appliquerFiltres();
    }

    @FXML
    private void handleFiltreDate() {
        appliquerFiltres();
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        dateDebut.setValue(null);
        dateFin.setValue(null);
        chargerSorties();
    }

    private void appliquerFiltres() {
        String terme = searchField.getText().toLowerCase().trim();
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        var filtree = masterList.filtered(s -> {
            boolean matchTerme = terme.isEmpty()
                    || s.getAccessoireNom().toLowerCase().contains(terme)
                    || (s.getServiceNom() != null && s.getServiceNom().toLowerCase().contains(terme))
                    || (s.getMotif() != null && s.getMotif().toLowerCase().contains(terme));

            boolean matchDate = true;
            if (s.getDateSortie() != null) {
                try {
                    LocalDate d = LocalDate.parse(s.getDateSortie().substring(0, 10));
                    if (debut != null && d.isBefore(debut)) matchDate = false;
                    if (fin != null && d.isAfter(fin)) matchDate = false;
                } catch (Exception ignored) {}
            }
            return matchTerme && matchDate;
        });

        tableSorties.setItems(filtree);
    }

    @FXML
    private void handleAjouter() {
        Dialog<SortieStock> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle sortie de stock");

        ButtonType btnOK = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(550);

        ComboBox<Accessoire> cbAccessoire = new ComboBox<>();
        ComboBox<Service> cbService = new ComboBox<>();
        TextField tfQuantite = new TextField("1");
        Label lblStockDispo = new Label("Stock disponible : -");
        lblStockDispo.setStyle("-fx-text-fill: #1a73e8; -fx-font-weight: bold;");

        DatePicker dpDate = new DatePicker(LocalDate.now());
        TextArea taMotif = new TextArea();
        taMotif.setPromptText("Ex: Demande urgente pour opération chirurgiale");
        taMotif.setPrefRowCount(3);

        try {
            cbAccessoire.setItems(FXCollections.observableArrayList(accessoireDAO.findAll()));
            if (!cbAccessoire.getItems().isEmpty()) {
                cbAccessoire.getSelectionModel().selectFirst();
                lblStockDispo.setText("Stock disponible : " + cbAccessoire.getValue().getQuantiteActuelle());
            }

            List<Service> servList = serviceDAO.findAll();
            Service aucunServ = new Service(0, "— Aucun service —", "");
            servList.add(0, aucunServ);
            cbService.setItems(FXCollections.observableArrayList(servList));
            cbService.getSelectionModel().selectFirst();
        } catch (Exception ignored) {}

        cbAccessoire.valueProperty().addListener((obs, old, acc) -> {
            if (acc != null) {
                lblStockDispo.setText("Stock disponible : " + acc.getQuantiteActuelle());
                if (acc.getQuantiteActuelle() == 0) {
                    lblStockDispo.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                } else {
                    lblStockDispo.setStyle("-fx-text-fill: #1a73e8; -fx-font-weight: bold;");
                }
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        addFormRow(grid, 0, "Accessoire *", cbAccessoire);
        grid.add(lblStockDispo, 1, 1);
        addFormRow(grid, 2, "Service destinataire", cbService);
        addFormRow(grid, 3, "Quantité demandée *", tfQuantite);
        addFormRow(grid, 4, "Date de sortie *", dpDate);
        addFormRow(grid, 5, "Motif / Remarque", taMotif);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != btnOK) return null;
            Accessoire acc = cbAccessoire.getValue();
            if (acc == null) {
                AlerteUtils.afficherErreur("Validation", "Veuillez sélectionner un accessoire.");
                return null;
            }
            int qteDemandee = ValidationUtils.parseInt(tfQuantite.getText());
            if (!ValidationUtils.isEntierPositif(tfQuantite.getText()) || qteDemandee <= 0) {
                AlerteUtils.afficherErreur("Validation", "La quantité doit être un nombre positif supérieur à 0.");
                return null;
            }
            if (qteDemandee > acc.getQuantiteActuelle()) {
                AlerteUtils.afficherErreur("Stock Insuffisant",
                        "Impossible d'effectuer la sortie !\nStock disponible: " + acc.getQuantiteActuelle() + ", Demandé: " + qteDemandee);
                return null;
            }

            SortieStock ss = new SortieStock();
            ss.setAccessoireId(acc.getId());
            Service s = cbService.getValue();
            ss.setServiceId(s != null ? s.getId() : 0);
            ss.setQuantite(qteDemandee);
            ss.setDateSortie(dpDate.getValue() != null ? dpDate.getValue().toString() + " 10:00:00" : DateUtils.maintenant());
            ss.setMotif(taMotif.getText().trim());
            return ss;
        });

        Optional<SortieStock> result = dialog.showAndWait();
        result.ifPresent(ss -> {
            try {
                stockService.enregistrerSortie(ss);
                AlerteUtils.afficherInfo("Succès", "Sortie enregistrée et stock décrémenté avec succès !");
                chargerSorties();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        });
    }

    private void handleSupprimer(SortieStock s) {
        if (s == null) return;
        if (AlerteUtils.confirmer("Supprimer", "Supprimer cette fiche de sortie ?")) {
            try {
                sortieDAO.delete(s.getId());
                chargerSorties();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleExportPDF() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Enregistrer le rapport PDF");
        fc.setInitialFileName("sorties_stock.pdf");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        File f = fc.showSaveDialog(tableSorties.getScene().getWindow());
        if (f != null) {
            try {
                ExportUtils.exportSortiesPDF(tableSorties.getItems(), f.getAbsolutePath(), SessionManager.getInstance().getNomEtablissement());
                AlerteUtils.afficherInfo("Succès", "Rapport PDF généré avec succès !");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur Export PDF", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleExportExcel() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Enregistrer le rapport Excel");
        fc.setInitialFileName("sorties_stock.xlsx");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        File f = fc.showSaveDialog(tableSorties.getScene().getWindow());
        if (f != null) {
            try {
                ExportUtils.exportSortiesExcel(tableSorties.getItems(), f.getAbsolutePath());
                AlerteUtils.afficherInfo("Succès", "Rapport Excel généré avec succès !");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur Export Excel", ex.getMessage());
            }
        }
    }

    private void addFormRow(GridPane g, int row, String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 12px;");
        lbl.setMinWidth(130);
        if (field instanceof Control c) c.setMaxWidth(Double.MAX_VALUE);
        g.add(lbl, 0, row);
        g.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }
}
