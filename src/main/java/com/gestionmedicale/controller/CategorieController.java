package com.gestionmedicale.controller;

import com.gestionmedicale.dao.CategorieDAO;
import com.gestionmedicale.model.Categorie;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur CRUD des catégories d'accessoires médicaux.
 */
public class CategorieController {

    @FXML private Label countLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private TableView<Categorie> tableCategories;
    @FXML private TableColumn<Categorie, Integer> colId;
    @FXML private TableColumn<Categorie, String> colNom;
    @FXML private TableColumn<Categorie, String> colDescription;
    @FXML private TableColumn<Categorie, String> colNbAccessoires;
    @FXML private TableColumn<Categorie, Void> colActions;

    private final CategorieDAO dao = new CategorieDAO();
    private ObservableList<Categorie> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().estAdmin());
        configurerColonnes();
        chargerCategories();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        colNbAccessoires.setCellValueFactory(d -> {
            // Récupérer le nb d'accessoires depuis les stats
            return new javafx.beans.property.SimpleStringProperty("—");
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnDel  = new Button("🗑️");
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon-danger");
                
                btnEdit.setOnAction(e -> handleModifier(getTableRow().getItem()));
                btnDel.setOnAction(e  -> handleSupprimer(getTableRow().getItem()));
                boolean canEdit = SessionManager.getInstance().estAdmin();
                btnEdit.setDisable(!canEdit);
                btnDel.setDisable(!canEdit);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(5, btnEdit, btnDel));
            }
        });
    }

    private void chargerCategories() {
        try {
            List<Categorie> list = dao.findAll();
            masterList = FXCollections.observableArrayList(list);
            tableCategories.setItems(masterList);
            countLabel.setText(list.size() + " catégorie(s)");
        } catch (Exception e) {
            AlerteUtils.afficherErreur("Erreur", "Impossible de charger les catégories : " + e.getMessage());
        }
    }

    @FXML private void handleRecherche() {
        String terme = searchField.getText().toLowerCase().trim();
        tableCategories.setItems(masterList.filtered(c ->
            terme.isEmpty() || c.getNom().toLowerCase().contains(terme)
            || (c.getDescription() != null && c.getDescription().toLowerCase().contains(terme))));
    }

    @FXML private void handleAjouter() { showDialog(null); }

    private void handleModifier(Categorie c) {
        if (c != null) showDialog(c);
    }

    private void handleSupprimer(Categorie c) {
        if (c == null) return;
        if (AlerteUtils.confirmer("Supprimer", "Supprimer la catégorie \"" + c.getNom() + "\" ?")) {
            try {
                dao.delete(c.getId());
                chargerCategories();
                AlerteUtils.afficherInfo("Succès", "Catégorie supprimée.");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer (des accessoires y sont peut-être liés) : " + ex.getMessage());
            }
        }
    }

    private void showDialog(Categorie categorie) {
        boolean isEdit = (categorie != null);
        Dialog<Categorie> dlg = new Dialog<>();
        dlg.setTitle(isEdit ? "Modifier la catégorie" : "Nouvelle catégorie");

        ButtonType ok = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextField tfNom  = new TextField(isEdit ? categorie.getNom() : "");
        TextField tfDesc = new TextField(isEdit ? (categorie.getDescription() != null ? categorie.getDescription() : "") : "");

        javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(15,
            labelField("Nom *", tfNom), labelField("Description", tfDesc));
        vbox.setPadding(new javafx.geometry.Insets(20));
        dlg.getDialogPane().setContent(vbox);
        dlg.getDialogPane().setPrefWidth(400);

        dlg.setResultConverter(btn -> {
            if (btn != ok) return null;
            if (ValidationUtils.isBlank(tfNom.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le nom est obligatoire."); return null;
            }
            Categorie c = isEdit ? categorie : new Categorie();
            c.setNom(tfNom.getText().trim());
            c.setDescription(tfDesc.getText().trim());
            return c;
        });

        Optional<Categorie> res = dlg.showAndWait();
        res.ifPresent(c -> {
            try {
                if (isEdit) dao.update(c); else dao.insert(c);
                chargerCategories();
                AlerteUtils.afficherInfo("Succès", isEdit ? "Catégorie modifiée." : "Catégorie ajoutée.");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        });
    }

    private javafx.scene.layout.VBox labelField(String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 12px;");
        if (field instanceof Control c) c.setMaxWidth(Double.MAX_VALUE);
        return new javafx.scene.layout.VBox(5, lbl, field);
    }
}
