package com.gestionmedicale.controller;

import com.gestionmedicale.dao.ServiceDAO;
import com.gestionmedicale.model.Service;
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

/**
 * Contrôleur CRUD des services hospitaliers.
 */
public class ServiceController {

    @FXML private Label countLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private TableView<Service> tableServices;
    @FXML private TableColumn<Service, Integer> colId;
    @FXML private TableColumn<Service, String>  colNom;
    @FXML private TableColumn<Service, String>  colDescription;
    @FXML private TableColumn<Service, Void>    colActions;

    private final ServiceDAO dao = new ServiceDAO();
    private ObservableList<Service> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().estAdmin());
        configurerColonnes();
        chargerServices();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnDel  = new Button("🗑️");
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon-danger");
                
                btnEdit.setOnAction(e -> showDialog(getTableRow().getItem()));
                btnDel.setOnAction(e  -> handleSupprimer(getTableRow().getItem()));
                boolean canEdit = SessionManager.getInstance().estAdmin();
                btnEdit.setDisable(!canEdit); btnDel.setDisable(!canEdit);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(5, btnEdit, btnDel));
            }
        });
    }

    private void chargerServices() {
        try {
            List<Service> list = dao.findAll();
            masterList = FXCollections.observableArrayList(list);
            tableServices.setItems(masterList);
            countLabel.setText(list.size() + " service(s)");
        } catch (Exception e) {
            AlerteUtils.afficherErreur("Erreur", e.getMessage());
        }
    }

    @FXML private void handleRecherche() {
        String t = searchField.getText().toLowerCase().trim();
        tableServices.setItems(masterList.filtered(s ->
            t.isEmpty() || s.getNom().toLowerCase().contains(t)
            || (s.getDescription() != null && s.getDescription().toLowerCase().contains(t))));
    }

    @FXML private void handleAjouter() { showDialog(null); }

    private void handleSupprimer(Service s) {
        if (s == null) return;
        if (AlerteUtils.confirmer("Supprimer", "Supprimer le service \"" + s.getNom() + "\" ?")) {
            try {
                dao.delete(s.getId());
                chargerServices();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        }
    }

    private void showDialog(Service service) {
        boolean isEdit = (service != null);
        Dialog<Service> dlg = new Dialog<>();
        dlg.setTitle(isEdit ? "Modifier le service" : "Nouveau service");
        dlg.getDialogPane().setPrefWidth(400);

        ButtonType ok = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        TextField tfNom  = new TextField(isEdit ? service.getNom() : "");
        TextField tfDesc = new TextField(isEdit ? (service.getDescription() != null ? service.getDescription() : "") : "");

        VBox vbox = new VBox(12, lf("Nom *", tfNom), lf("Description", tfDesc));
        vbox.setPadding(new Insets(20));
        dlg.getDialogPane().setContent(vbox);

        dlg.setResultConverter(btn -> {
            if (btn != ok) return null;
            if (ValidationUtils.isBlank(tfNom.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le nom est obligatoire."); return null;
            }
            Service sv = isEdit ? service : new Service();
            sv.setNom(tfNom.getText().trim());
            sv.setDescription(tfDesc.getText().trim());
            return sv;
        });

        dlg.showAndWait().ifPresent(sv -> {
            try {
                if (isEdit) dao.update(sv); else dao.insert(sv);
                chargerServices();
                AlerteUtils.afficherInfo("Succès", isEdit ? "Service modifié." : "Service ajouté.");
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
}
