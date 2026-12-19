package com.gestionmedicale.controller;

import com.gestionmedicale.dao.FournisseurDAO;
import com.gestionmedicale.model.Fournisseur;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur CRUD des fournisseurs d'accessoires médicaux.
 */
public class FournisseurController {

    @FXML private Label countLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private TableView<Fournisseur> tableFournisseurs;
    @FXML private TableColumn<Fournisseur, Integer> colId;
    @FXML private TableColumn<Fournisseur, String> colNom;
    @FXML private TableColumn<Fournisseur, String> colTelephone;
    @FXML private TableColumn<Fournisseur, String> colEmail;
    @FXML private TableColumn<Fournisseur, String> colResponsable;
    @FXML private TableColumn<Fournisseur, String> colAdresse;
    @FXML private TableColumn<Fournisseur, Void> colActions;

    private final FournisseurDAO dao = new FournisseurDAO();
    private ObservableList<Fournisseur> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().peutModifier());
        configurerColonnes();
        chargerFournisseurs();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colResponsable.setCellValueFactory(new PropertyValueFactory<>("responsable"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnDel  = new Button("🗑️");
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon-danger");
                
                btnEdit.setOnAction(e -> handleModifier(getTableRow().getItem()));
                btnDel.setOnAction(e  -> handleSupprimer(getTableRow().getItem()));
                boolean canEdit = SessionManager.getInstance().peutModifier();
                btnEdit.setDisable(!canEdit); btnDel.setDisable(!canEdit);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(5, btnEdit, btnDel));
            }
        });
    }

    private void chargerFournisseurs() {
        try {
            List<Fournisseur> list = dao.findAll();
            masterList = FXCollections.observableArrayList(list);
            tableFournisseurs.setItems(masterList);
            countLabel.setText(list.size() + " fournisseur(s)");
        } catch (Exception e) {
            AlerteUtils.afficherErreur("Erreur", e.getMessage());
        }
    }

    @FXML private void handleRecherche() {
        String t = searchField.getText().toLowerCase().trim();
        tableFournisseurs.setItems(masterList.filtered(f ->
            t.isEmpty() || f.getNom().toLowerCase().contains(t)
            || (f.getTelephone() != null && f.getTelephone().contains(t))
            || (f.getEmail() != null && f.getEmail().toLowerCase().contains(t))));
    }

    @FXML private void handleAjouter() { showDialog(null); }
    private void handleModifier(Fournisseur f) { if (f != null) showDialog(f); }

    private void handleSupprimer(Fournisseur f) {
        if (f == null) return;
        if (AlerteUtils.confirmer("Supprimer", "Supprimer le fournisseur \"" + f.getNom() + "\" ?")) {
            try {
                dao.delete(f.getId());
                chargerFournisseurs();
                AlerteUtils.afficherInfo("Succès", "Fournisseur supprimé.");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        }
    }

    private void showDialog(Fournisseur fournisseur) {
        boolean isEdit = (fournisseur != null);
        Dialog<Fournisseur> dlg = new Dialog<>();
        dlg.setTitle(isEdit ? "Modifier le fournisseur" : "Nouveau fournisseur");
        dlg.getDialogPane().setPrefWidth(450);

        ButtonType ok = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextField tfNom  = new TextField(isEdit ? fournisseur.getNom() : "");
        TextField tfTel  = new TextField(isEdit ? safeStr(fournisseur.getTelephone()) : "");
        TextField tfEmail = new TextField(isEdit ? safeStr(fournisseur.getEmail()) : "");
        TextField tfAdresse = new TextField(isEdit ? safeStr(fournisseur.getAdresse()) : "");
        TextField tfResp = new TextField(isEdit ? safeStr(fournisseur.getResponsable()) : "");

        VBox vbox = new VBox(12,
            lf("Nom *", tfNom), lf("Téléphone", tfTel), lf("Email", tfEmail),
            lf("Adresse", tfAdresse), lf("Responsable", tfResp));
        vbox.setPadding(new Insets(20));
        dlg.getDialogPane().setContent(vbox);

        dlg.setResultConverter(btn -> {
            if (btn != ok) return null;
            if (ValidationUtils.isBlank(tfNom.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le nom est obligatoire."); return null;
            }
            Fournisseur f = isEdit ? fournisseur : new Fournisseur();
            f.setNom(tfNom.getText().trim());
            f.setTelephone(tfTel.getText().trim());
            f.setEmail(tfEmail.getText().trim());
            f.setAdresse(tfAdresse.getText().trim());
            f.setResponsable(tfResp.getText().trim());
            return f;
        });

        dlg.showAndWait().ifPresent(f -> {
            try {
                if (isEdit) dao.update(f); else dao.insert(f);
                chargerFournisseurs();
                AlerteUtils.afficherInfo("Succès", isEdit ? "Fournisseur modifié." : "Fournisseur ajouté.");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        });
    }

    private VBox lf(String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size:12px;");
        if (field instanceof Control c) c.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, lbl, field);
    }
    private String safeStr(String s) { return s != null ? s : ""; }
}
