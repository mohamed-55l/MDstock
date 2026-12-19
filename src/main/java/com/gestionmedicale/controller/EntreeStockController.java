package com.gestionmedicale.controller;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.EntreeStockDAO;
import com.gestionmedicale.dao.FournisseurDAO;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.EntreeStock;
import com.gestionmedicale.model.Fournisseur;
import com.gestionmedicale.service.StockService;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.DateUtils;
import com.gestionmedicale.utils.ExportUtils;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;
import javafx.beans.property.SimpleObjectProperty;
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
 * Contrôleur pour la gestion des entrées de stock.
 */
public class EntreeStockController {

    @FXML private Label countLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;

    @FXML private TableView<EntreeStock> tableEntrees;
    @FXML private TableColumn<EntreeStock, Integer> colId;
    @FXML private TableColumn<EntreeStock, String> colAccessoire;
    @FXML private TableColumn<EntreeStock, String> colFournisseur;
    @FXML private TableColumn<EntreeStock, Integer> colQuantite;
    @FXML private TableColumn<EntreeStock, Double> colPrix;
    @FXML private TableColumn<EntreeStock, Double> colMontant;
    @FXML private TableColumn<EntreeStock, String> colDate;
    @FXML private TableColumn<EntreeStock, String> colObservation;
    @FXML private TableColumn<EntreeStock, String> colUtilisateur;
    @FXML private TableColumn<EntreeStock, Void> colActions;

    private final StockService stockService = new StockService();
    private final EntreeStockDAO entreeDAO = new EntreeStockDAO();
    private final AccessoireDAO accessoireDAO = new AccessoireDAO();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAO();

    private ObservableList<EntreeStock> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().peutModifier());
        configurerColonnes();
        chargerEntrees();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAccessoire.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccessoireNom()));
        colFournisseur.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFournisseurNom() != null ? d.getValue().getFournisseurNom() : "-"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f %s", v, SessionManager.getInstance().getDevise()));
            }
        });

        colMontant.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getMontantTotal()));
        colMontant.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f %s", v, SessionManager.getInstance().getDevise()));
            }
        });

        colDate.setCellValueFactory(d -> new SimpleStringProperty(DateUtils.formatDateSQLite(d.getValue().getDateEntree())));
        colObservation.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getObservation() != null ? d.getValue().getObservation() : "-"));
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

    private void chargerEntrees() {
        new Thread(() -> {
            try {
                List<EntreeStock> list = entreeDAO.findAll();
                javafx.application.Platform.runLater(() -> {
                    masterList = FXCollections.observableArrayList(list);
                    tableEntrees.setItems(masterList);
                    countLabel.setText(list.size() + " entrée(s) de stock enregistrée(s)");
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
        chargerEntrees();
    }

    private void appliquerFiltres() {
        String terme = searchField.getText().toLowerCase().trim();
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        var filtree = masterList.filtered(e -> {
            boolean matchTerme = terme.isEmpty()
                    || e.getAccessoireNom().toLowerCase().contains(terme)
                    || (e.getFournisseurNom() != null && e.getFournisseurNom().toLowerCase().contains(terme))
                    || (e.getObservation() != null && e.getObservation().toLowerCase().contains(terme));

            boolean matchDate = true;
            if (e.getDateEntree() != null) {
                try {
                    LocalDate d = LocalDate.parse(e.getDateEntree().substring(0, 10));
                    if (debut != null && d.isBefore(debut)) matchDate = false;
                    if (fin != null && d.isAfter(fin)) matchDate = false;
                } catch (Exception ignored) {}
            }
            return matchTerme && matchDate;
        });

        tableEntrees.setItems(filtree);
    }

    @FXML
    private void handleAjouter() {
        Dialog<EntreeStock> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle entrée de stock");

        ButtonType btnOK = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(550);

        ComboBox<Accessoire> cbAccessoire = new ComboBox<>();
        ComboBox<Fournisseur> cbFournisseur = new ComboBox<>();
        TextField tfQuantite = new TextField("1");
        TextField tfPrix = new TextField("0.0");
        DatePicker dpDate = new DatePicker(LocalDate.now());
        TextArea taObs = new TextArea();
        taObs.setPrefRowCount(3);

        try {
            cbAccessoire.setItems(FXCollections.observableArrayList(accessoireDAO.findAll()));
            if (!cbAccessoire.getItems().isEmpty()) cbAccessoire.getSelectionModel().selectFirst();

            List<Fournisseur> fournList = fournisseurDAO.findAll();
            Fournisseur aucunFourn = new Fournisseur(0, "— Aucun fournisseur —", "", "", "", "");
            fournList.add(0, aucunFourn);
            cbFournisseur.setItems(FXCollections.observableArrayList(fournList));
            cbFournisseur.getSelectionModel().selectFirst();
        } catch (Exception ignored) {}

        // Auto-remplir le prix quand un accessoire est choisi
        cbAccessoire.valueProperty().addListener((obs, old, acc) -> {
            if (acc != null) {
                tfPrix.setText(String.valueOf(acc.getPrixUnitaire()));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        addFormRow(grid, 0, "Accessoire *", cbAccessoire);
        addFormRow(grid, 1, "Fournisseur", cbFournisseur);
        addFormRow(grid, 2, "Quantité livreé *", tfQuantite);
        addFormRow(grid, 3, "Prix unitaire", tfPrix);
        addFormRow(grid, 4, "Date d'entrée *", dpDate);
        addFormRow(grid, 5, "Observation", taObs);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != btnOK) return null;
            Accessoire acc = cbAccessoire.getValue();
            if (acc == null) {
                AlerteUtils.afficherErreur("Validation", "Veuillez sélectionner un accessoire.");
                return null;
            }
            if (!ValidationUtils.isEntierPositif(tfQuantite.getText()) || ValidationUtils.parseInt(tfQuantite.getText()) <= 0) {
                AlerteUtils.afficherErreur("Validation", "La quantité doit être un nombre positif supérieur à 0.");
                return null;
            }

            EntreeStock es = new EntreeStock();
            es.setAccessoireId(acc.getId());
            Fournisseur f = cbFournisseur.getValue();
            es.setFournisseurId(f != null ? f.getId() : 0);
            es.setQuantite(ValidationUtils.parseInt(tfQuantite.getText()));
            es.setPrix(ValidationUtils.parseDouble(tfPrix.getText()));
            es.setDateEntree(dpDate.getValue() != null ? dpDate.getValue().toString() + " 10:00:00" : DateUtils.maintenant());
            es.setObservation(taObs.getText().trim());
            return es;
        });

        Optional<EntreeStock> result = dialog.showAndWait();
        result.ifPresent(es -> {
            try {
                stockService.enregistrerEntree(es);
                AlerteUtils.afficherInfo("Succès", "Entrée enregistrée et stock mis à jour !");
                chargerEntrees();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        });
    }

    private void handleSupprimer(EntreeStock e) {
        if (e == null) return;
        if (AlerteUtils.confirmer("Supprimer", "Supprimer cette fiche d'entrée ? (Remarque: cela n'annule pas la quantité déjà ajoutée au stock)")) {
            try {
                entreeDAO.delete(e.getId());
                chargerEntrees();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleExportPDF() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Enregistrer le rapport PDF");
        fc.setInitialFileName("entrees_stock.pdf");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        File f = fc.showSaveDialog(tableEntrees.getScene().getWindow());
        if (f != null) {
            try {
                ExportUtils.exportEntreesPDF(tableEntrees.getItems(), f.getAbsolutePath(), SessionManager.getInstance().getNomEtablissement());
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
        fc.setInitialFileName("entrees_stock.xlsx");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx"));
        File f = fc.showSaveDialog(tableEntrees.getScene().getWindow());
        if (f != null) {
            try {
                ExportUtils.exportEntreesExcel(tableEntrees.getItems(), f.getAbsolutePath());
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
