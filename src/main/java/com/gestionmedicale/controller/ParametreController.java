package com.gestionmedicale.controller;

import com.gestionmedicale.dao.UtilisateurDAO;
import com.gestionmedicale.model.Utilisateur;
import com.gestionmedicale.utils.AlerteUtils;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour les paramètres généraux et la gestion des utilisateurs.
 */
public class ParametreController {

    @FXML private TextField nomEtablissementField;
    @FXML private TextField adresseField;
    @FXML private TextField telephoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> deviseCombo;

    @FXML private ToggleGroup themeGroup;
    @FXML private RadioButton themeClair;
    @FXML private RadioButton themeSombre;

    @FXML private VBox panelUtilisateurs;
    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colUtilNom;
    @FXML private TableColumn<Utilisateur, String> colUtilEmail;
    @FXML private TableColumn<Utilisateur, String> colUtilRole;
    @FXML private TableColumn<Utilisateur, String> colUtilActif;
    @FXML private TableColumn<Utilisateur, Void> colUtilActions;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private ObservableList<Utilisateur> masterUsersList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Charger les paramètres actuels
        nomEtablissementField.setText(SessionManager.getInstance().getNomEtablissement());
        deviseCombo.setItems(FXCollections.observableArrayList("MAD (DH)", "EUR (€)", "USD ($)", "CAD ($)", "TND (DT)"));
        deviseCombo.getSelectionModel().select(
            switch (SessionManager.getInstance().getDevise()) {
                case "EUR" -> 1;
                case "USD" -> 2;
                case "CAD" -> 3;
                case "TND" -> 4;
                default -> 0;
            }
        );

        if (!SessionManager.getInstance().estAdmin()) {
            panelUtilisateurs.setVisible(false);
            panelUtilisateurs.setManaged(false);
        } else {
            configurerColonnesUtilisateurs();
            chargerUtilisateurs();
        }
    }

    private void configurerColonnesUtilisateurs() {
        colUtilNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNomComplet()));
        colUtilEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colUtilRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoleDisplay()));
        colUtilActif.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isActif() ? "✅ Oui" : "❌ Non"));

        colUtilActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnDel = new Button("🗑️");
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon-danger");
                

                btnEdit.setOnAction(e -> handleModifierUtilisateur(getTableRow().getItem()));
                btnDel.setOnAction(e -> handleSupprimerUtilisateur(getTableRow().getItem()));
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Utilisateur u = getTableRow().getItem();
                    // Ne pas pouvoir se supprimer soi-même
                    btnDel.setDisable(u.getId() == SessionManager.getInstance().getUtilisateurConnecte().getId());
                    setGraphic(new HBox(5, btnEdit, btnDel));
                }
            }
        });
    }

    private void chargerUtilisateurs() {
        new Thread(() -> {
            try {
                List<Utilisateur> list = utilisateurDAO.findAll();
                javafx.application.Platform.runLater(() -> {
                    masterUsersList = FXCollections.observableArrayList(list);
                    tableUtilisateurs.setItems(masterUsersList);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void handleSauvegarder() {
        String nomEtab = nomEtablissementField.getText().trim();
        if (!nomEtab.isEmpty()) {
            SessionManager.getInstance().setNomEtablissement(nomEtab);
        }
        String selectedDevise = deviseCombo.getValue();
        if (selectedDevise != null) {
            String codeDevise = selectedDevise.substring(0, 3);
            SessionManager.getInstance().setDevise(codeDevise);
        }

        AlerteUtils.afficherInfo("Succès", "Les paramètres de l'application ont été sauvegardés.");
    }

    @FXML
    private void handleAjouterUtilisateur() {
        showUtilisateurDialog(null);
    }

    private void handleModifierUtilisateur(Utilisateur u) {
        if (u != null) showUtilisateurDialog(u);
    }

    private void handleSupprimerUtilisateur(Utilisateur u) {
        if (u == null) return;
        if (u.getId() == SessionManager.getInstance().getUtilisateurConnecte().getId()) {
            AlerteUtils.afficherErreur("Action interdite", "Vous ne pouvez pas supprimer votre propre compte !");
            return;
        }

        if (AlerteUtils.confirmer("Supprimer l'utilisateur",
                "Voulez-vous vraiment supprimer le compte de " + u.getNomComplet() + " ?")) {
            try {
                utilisateurDAO.delete(u.getId());
                chargerUtilisateurs();
                AlerteUtils.afficherInfo("Succès", "Utilisateur supprimé.");
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        }
    }

    private void showUtilisateurDialog(Utilisateur utilisateur) {
        boolean isEdit = (utilisateur != null);
        Dialog<Utilisateur> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier l'utilisateur" : "Créer un nouvel utilisateur");

        ButtonType btnOK = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(500);

        TextField tfNom = new TextField(isEdit ? utilisateur.getNom() : "");
        TextField tfPrenom = new TextField(isEdit ? utilisateur.getPrenom() : "");
        TextField tfEmail = new TextField(isEdit ? utilisateur.getEmail() : "");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText(isEdit ? "Laisser vide pour conserver le mot de passe actuel" : "Minimum 6 caractères");

        ComboBox<Utilisateur.Role> cbRole = new ComboBox<>();
        cbRole.setItems(FXCollections.observableArrayList(Utilisateur.Role.values()));
        cbRole.getSelectionModel().select(isEdit ? utilisateur.getRole() : Utilisateur.Role.MAGASINIER);

        CheckBox chkActif = new CheckBox("Compte actif");
        chkActif.setSelected(isEdit ? utilisateur.isActif() : true);

        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        addFormRow(grid, 0, "Nom *", tfNom);
        addFormRow(grid, 1, "Prénom", tfPrenom);
        addFormRow(grid, 2, "Email *", tfEmail);
        addFormRow(grid, 3, isEdit ? "Nouveau mot de passe" : "Mot de passe *", pfPassword);
        addFormRow(grid, 4, "Rôle *", cbRole);
        grid.add(chkActif, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != btnOK) return null;
            if (ValidationUtils.isBlank(tfNom.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le nom est obligatoire."); return null;
            }
            if (!ValidationUtils.isEmailValide(tfEmail.getText())) {
                AlerteUtils.afficherErreur("Validation", "Adresse email invalide."); return null;
            }
            if (!isEdit && ValidationUtils.isBlank(pfPassword.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le mot de passe est obligatoire pour un nouveau compte."); return null;
            }

            Utilisateur u = isEdit ? utilisateur : new Utilisateur();
            u.setNom(tfNom.getText().trim());
            u.setPrenom(tfPrenom.getText().trim());
            u.setEmail(tfEmail.getText().trim());
            if (!ValidationUtils.isBlank(pfPassword.getText())) {
                u.setMotDePasse(ValidationUtils.hashSHA256(pfPassword.getText()));
            }
            u.setRole(cbRole.getValue());
            u.setActif(chkActif.isSelected());
            return u;
        });

        Optional<Utilisateur> result = dialog.showAndWait();
        result.ifPresent(u -> {
            try {
                if (isEdit) {
                    utilisateurDAO.update(u);
                    if (!ValidationUtils.isBlank(pfPassword.getText())) {
                        utilisateurDAO.updateMotDePasse(u.getId(), u.getMotDePasse());
                    }
                    AlerteUtils.afficherInfo("Succès", "Utilisateur mis à jour.");
                } else {
                    if (utilisateurDAO.emailExiste(u.getEmail())) {
                        AlerteUtils.afficherErreur("Erreur", "Cet email est déjà utilisé par un autre utilisateur.");
                        return;
                    }
                    utilisateurDAO.insert(u);
                    AlerteUtils.afficherInfo("Succès", "Utilisateur créé avec succès.");
                }
                chargerUtilisateurs();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", ex.getMessage());
            }
        });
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
