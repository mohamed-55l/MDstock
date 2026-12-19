package com.gestionmedicale.controller;

import com.gestionmedicale.dao.AccessoireDAO;
import com.gestionmedicale.dao.CategorieDAO;
import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.Categorie;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.DateUtils;
import com.gestionmedicale.utils.SessionManager;
import com.gestionmedicale.utils.ValidationUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur de la gestion des accessoires médicaux.
 * Fournit CRUD complet avec recherche, filtre et colorisation du statut.
 */
public class AccessoireController {

    @FXML private Label countLabel;
    @FXML private Label totalLabel;
    @FXML private Button btnAjouter;
    @FXML private TextField searchField;
    @FXML private ComboBox<Categorie> categorieFilter;
    @FXML private ComboBox<String> alerteFilter;
    @FXML private FlowPane cardsPane;

    private final AccessoireDAO accessoireDAO = new AccessoireDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();
    private ObservableList<Accessoire> masterList = FXCollections.observableArrayList();
    private String photoChoisie = null;

    @FXML
    public void initialize() {
        btnAjouter.setDisable(!SessionManager.getInstance().peutModifier());
        chargerFiltres();
        chargerAccessoires();
    }

    private void chargerFiltres() {
        try {
            // Catégories
            Categorie toutesCategories = new Categorie(0, "Toutes les catégories", "");
            List<Categorie> cats = categorieDAO.findAll();
            cats.add(0, toutesCategories);
            categorieFilter.setItems(FXCollections.observableArrayList(cats));
            categorieFilter.getSelectionModel().selectFirst();

            // Statut alerte
            alerteFilter.setItems(FXCollections.observableArrayList(
                "Tous les statuts", "✅ Normal", "⚠️ Stock faible", "🚫 Rupture",
                "📅 Expiré", "⏰ Bientôt expiré"
            ));
            alerteFilter.getSelectionModel().selectFirst();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void chargerAccessoires() {
        new Thread(() -> {
            try {
                List<Accessoire> list = accessoireDAO.findAll();
                javafx.application.Platform.runLater(() -> {
                    masterList = FXCollections.observableArrayList(list);
                    afficherCartes(masterList);
                    countLabel.setText(list.size() + " médicament(s) au total");
                    totalLabel.setText("Total : " + list.size() + " articles");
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
    private void handleFiltreCategorie() {
        appliquerFiltres();
    }

    @FXML
    private void handleFiltreAlerte() {
        appliquerFiltres();
    }

    private void appliquerFiltres() {
        String terme = searchField.getText().toLowerCase().trim();
        Categorie cat = categorieFilter.getValue();
        String alerte = alerteFilter.getValue();

        var filtree = masterList.filtered(a -> {
            boolean matchTerme = terme.isEmpty()
                || a.getNom().toLowerCase().contains(terme)
                || a.getReference().toLowerCase().contains(terme)
                || (a.getMarque() != null && a.getMarque().toLowerCase().contains(terme))
                || (a.getCategorieNom() != null && a.getCategorieNom().toLowerCase().contains(terme));

            boolean matchCat = (cat == null || cat.getId() == 0 || a.getCategorieId() == cat.getId());

            boolean matchAlerte = (alerte == null || alerte.startsWith("Tous"))
                || (alerte.contains("Normal") && "NORMAL".equals(a.getStatutAlerte()))
                || (alerte.contains("faible") && "FAIBLE".equals(a.getStatutAlerte()))
                || (alerte.contains("Rupture") && "RUPTURE".equals(a.getStatutAlerte()))
                || (alerte.contains("Expiré") && "EXPIRE".equals(a.getStatutAlerte()))
                || (alerte.contains("Bientôt") && "BIENTOT_EXPIRE".equals(a.getStatutAlerte()));

            return matchTerme && matchCat && matchAlerte;
        });

        afficherCartes(filtree);
        totalLabel.setText("Affiché : " + filtree.size() + " article(s)");
    }

    private void afficherCartes(List<Accessoire> medicaments) {
        cardsPane.getChildren().clear();
        for (Accessoire medicament : medicaments) {
            cardsPane.getChildren().add(creerCarte(medicament));
        }
    }

    private VBox creerCarte(Accessoire medicament) {
        VBox carte = new VBox(10);
        carte.setPrefWidth(300);
        carte.setMinHeight(220);
        carte.getStyleClass().add("medicine-card");
        carte.setOnMouseClicked(event -> afficherDetails(medicament));

        Label nom = new Label(safeStr(medicament.getNom()));
        nom.getStyleClass().add("medicine-card-title");
        nom.setWrapText(true);

        Label reference = new Label("Réf. " + safeStr(medicament.getReference()));
        reference.getStyleClass().add("medicine-card-meta");

        Label categorie = new Label("Catégorie : " + safeStr(medicament.getCategorieNom()));
        categorie.getStyleClass().add("medicine-card-meta");

        Label stock = new Label("Stock : " + medicament.getQuantiteActuelle()
            + " / minimum " + medicament.getQuantiteMinimale());
        stock.getStyleClass().add("medicine-card-value");

        Label expiration = new Label("Expiration : " + (medicament.getDateExpiration() != null
            ? DateUtils.formatDate(medicament.getDateExpiration())
            : "Non renseignée"));
        expiration.getStyleClass().add("medicine-card-value");

        Label statut = new Label(libelleStatut(medicament.getStatutAlerte()));
        statut.getStyleClass().add("badge");
        statut.getStyleClass().add(styleStatut(medicament.getStatutAlerte()));

        Region espace = new Region();
        VBox.setVgrow(espace, Priority.ALWAYS);
        Button modifier = new Button("✏️ Modifier");
        modifier.getStyleClass().add("btn-secondary");
        modifier.setDisable(!SessionManager.getInstance().peutModifier());
        modifier.setOnAction(event -> {
            event.consume();
            handleModifier(medicament);
        });
        Button supprimer = new Button("🗑️");
        supprimer.getStyleClass().add("btn-icon-danger");
        supprimer.setTooltip(new Tooltip("Supprimer"));
        supprimer.setDisable(!SessionManager.getInstance().peutModifier());
        supprimer.setOnAction(event -> {
            event.consume();
            handleSupprimer(medicament);
        });
        HBox actions = new HBox(8, modifier, supprimer);
        actions.setAlignment(Pos.CENTER_RIGHT);

        carte.getChildren().addAll(nom, reference, categorie, stock, expiration, statut, espace, actions);
        return carte;
    }

    private String libelleStatut(String statut) {
        return switch (statut) {
            case "RUPTURE" -> "🚫 Rupture";
            case "FAIBLE" -> "⚠️ Stock faible";
            case "EXPIRE" -> "📅 Expiré";
            case "BIENTOT_EXPIRE" -> "⏰ Bientôt expiré";
            default -> "✅ Normal";
        };
    }

    private String styleStatut(String statut) {
        return switch (statut) {
            case "RUPTURE" -> "badge-danger";
            case "FAIBLE" -> "badge-warning";
            default -> "badge-info";
        };
    }

    @FXML
    private void handleActualiser() {
        searchField.clear();
        categorieFilter.getSelectionModel().selectFirst();
        alerteFilter.getSelectionModel().selectFirst();
        chargerAccessoires();
    }

    @FXML
    private void handleAjouter() {
        showFormDialog(null);
    }

    private void handleModifier(Accessoire a) {
        if (a == null) return;
        showFormDialog(a);
    }

    private void handleSupprimer(Accessoire a) {
        if (a == null) return;
        if (AlerteUtils.confirmer("Supprimer",
                "Supprimer le médicament \"" + a.getNom() + "\" ?\nCette action est irréversible.")) {
            try {
                accessoireDAO.delete(a.getId());
                masterList.remove(a);
                AlerteUtils.afficherInfo("Supprimé", "Médicament supprimé avec succès.");
                chargerAccessoires();
            } catch (Exception ex) {
                AlerteUtils.afficherErreur("Erreur", "Impossible de supprimer : " + ex.getMessage());
            }
        }
    }

    private void afficherDetails(Accessoire a) {
        Alert dlg = new Alert(Alert.AlertType.INFORMATION);
        dlg.setTitle("Détails — " + a.getNom());
        dlg.setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        String[][] data = {
            {"Référence :", a.getReference()},
            {"Nom :", a.getNom()},
            {"Catégorie :", a.getCategorieNom() != null ? a.getCategorieNom() : "-"},
            {"Marque :", a.getMarque() != null ? a.getMarque() : "-"},
            {"Quantité actuelle :", String.valueOf(a.getQuantiteActuelle())},
            {"Quantité minimale :", String.valueOf(a.getQuantiteMinimale())},
            {"Prix unitaire :", String.format("%.2f %s", a.getPrixUnitaire(), SessionManager.getInstance().getDevise())},
            {"Date expiration :", a.getDateExpiration() != null ? DateUtils.formatDate(a.getDateExpiration()) : "Non renseignée"},
            {"Emplacement :", a.getEmplacement() != null ? a.getEmplacement() : "-"},
            {"Code-barres :", a.getCodeBarres() != null ? a.getCodeBarres() : "-"},
            {"Statut :", a.getStatutAlerte()},
            {"Valeur totale :", String.format("%.2f %s", a.getValeurTotale(), SessionManager.getInstance().getDevise())},
            {"Description :", a.getDescription() != null ? a.getDescription() : "-"},
        };

        for (int i = 0; i < data.length; i++) {
            Label lbl = new Label(data[i][0]);
            lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
            Label val = new Label(data[i][1]);
            val.setWrapText(true);
            grid.add(lbl, 0, i);
            grid.add(val, 1, i);
        }

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().setPrefWidth(600);
        dlg.showAndWait();
    }

    // ===== FORMULAIRE AJOUT/MODIFICATION =====
    private void showFormDialog(Accessoire accessoire) {
        boolean isEdit = (accessoire != null);
        Dialog<Accessoire> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le médicament" : "Nouveau médicament");

        ButtonType btnOK = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOK, btnCancel);
        dialog.getDialogPane().setPrefWidth(650);
        dialog.getDialogPane().setMinHeight(600);

        // Champs
        TextField tfRef   = new TextField(isEdit ? accessoire.getReference() : "");
        tfRef.setPromptText("Optionnelle (auto-générée si vide)");
        TextField tfNom   = new TextField(isEdit ? accessoire.getNom() : "");
        TextField tfMarque = new TextField(isEdit ? safeStr(accessoire.getMarque()) : "");
        TextField tfDesc   = new TextField(isEdit ? safeStr(accessoire.getDescription()) : "");
        TextField tfQteAct = new TextField(isEdit ? String.valueOf(accessoire.getQuantiteActuelle()) : "0");
        TextField tfQteMin = new TextField(isEdit ? String.valueOf(accessoire.getQuantiteMinimale()) : "10");
        TextField tfPrix   = new TextField(isEdit ? String.valueOf(accessoire.getPrixUnitaire()) : "0.0");
        TextField tfEmplacement = new TextField(isEdit ? safeStr(accessoire.getEmplacement()) : "");
        TextField tfCodeBarres  = new TextField(isEdit ? safeStr(accessoire.getCodeBarres()) : "");
        DatePicker dpExpiration = new DatePicker(isEdit ? accessoire.getDateExpiration() : null);
        dpExpiration.setPromptText("Optionnelle");

        ComboBox<Categorie> cbCategorie = new ComboBox<>();
        try {
            List<Categorie> cats = categorieDAO.findAll();
            Categorie aucune = new Categorie(0, "— Aucune catégorie —", "");
            cats.add(0, aucune);
            cbCategorie.setItems(FXCollections.observableArrayList(cats));
            if (isEdit) {
                cats.stream().filter(c -> c.getId() == accessoire.getCategorieId())
                    .findFirst().ifPresent(cbCategorie::setValue);
            } else {
                cbCategorie.getSelectionModel().selectFirst();
            }
        } catch (Exception ignored) {}

        // Photo
        Label lblPhoto = new Label("Aucune photo sélectionnée");
        photoChoisie = isEdit ? accessoire.getPhotoPath() : null;
        if (photoChoisie != null) lblPhoto.setText(new File(photoChoisie).getName());
        Button btnPhoto = new Button("📷 Choisir une photo");
        btnPhoto.getStyleClass().add("btn-secondary");
        btnPhoto.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Choisir une image");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif"));
            File f = fc.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (f != null) { photoChoisie = f.getAbsolutePath(); lblPhoto.setText(f.getName()); }
        });

        // Layout du formulaire
        GridPane grid = new GridPane();
        grid.setHgap(15); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        addFormRow(grid, 0, "Référence", tfRef);
        addFormRow(grid, 1, "Nom *", tfNom);
        addFormRow(grid, 2, "Catégorie", cbCategorie);
        addFormRow(grid, 3, "Marque", tfMarque);
        addFormRow(grid, 4, "Description", tfDesc);
        addFormRow(grid, 5, "Qté actuelle *", tfQteAct);
        addFormRow(grid, 6, "Qté minimale *", tfQteMin);
        addFormRow(grid, 7, "Prix unitaire", tfPrix);
        addFormRow(grid, 8, "Date expiration", dpExpiration);
        addFormRow(grid, 9, "Emplacement", tfEmplacement);
        addFormRow(grid, 10, "Code-barres", tfCodeBarres);
        grid.add(new Label("Photo"), 0, 11);
        HBox photoBox = new HBox(10, btnPhoto, lblPhoto);
        photoBox.setAlignment(Pos.CENTER_LEFT);
        grid.add(photoBox, 1, 11);

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        dialog.getDialogPane().setContent(sp);

        // Résultat
        dialog.setResultConverter(btn -> {
            if (btn != btnOK) return null;
            // Validation
            if (ValidationUtils.isBlank(tfNom.getText())) {
                AlerteUtils.afficherErreur("Validation", "Le nom est obligatoire."); return null;
            }
            if (!ValidationUtils.isEntierPositif(tfQteAct.getText())) {
                AlerteUtils.afficherErreur("Validation", "Quantité actuelle invalide."); return null;
            }
            if (!ValidationUtils.isEntierPositif(tfQteMin.getText())) {
                AlerteUtils.afficherErreur("Validation", "Quantité minimale invalide."); return null;
            }

            Accessoire a = isEdit ? accessoire : new Accessoire();
            String ref = tfRef.getText().trim();
            if (ref.isEmpty()) {
                ref = "REF-" + (System.currentTimeMillis() % 1000000);
            }
            a.setReference(ref);
            a.setNom(tfNom.getText().trim());
            a.setMarque(tfMarque.getText().trim());
            a.setDescription(tfDesc.getText().trim());
            a.setQuantiteActuelle(ValidationUtils.parseInt(tfQteAct.getText()));
            a.setQuantiteMinimale(ValidationUtils.parseInt(tfQteMin.getText()));
            a.setPrixUnitaire(ValidationUtils.parseDouble(tfPrix.getText()));
            a.setDateExpiration(dpExpiration.getValue());
            a.setEmplacement(tfEmplacement.getText().trim());
            a.setCodeBarres(tfCodeBarres.getText().trim());
            a.setPhotoPath(photoChoisie);
            Categorie cat = cbCategorie.getValue();
            a.setCategorieId(cat != null ? cat.getId() : 0);
            return a;
        });

        Optional<Accessoire> result = dialog.showAndWait();
        result.ifPresent(a -> {
            try {
                if (isEdit) {
                    accessoireDAO.update(a);
                    AlerteUtils.afficherInfo("Succès", "Accessoire modifié avec succès.");
                } else {
                    accessoireDAO.insert(a);
                    AlerteUtils.afficherInfo("Succès", "Accessoire ajouté avec succès.");
                }
                chargerAccessoires();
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

    private String safeStr(String s) { return s != null ? s : ""; }
}
