package com.gestionmedicale.controller;

import com.gestionmedicale.MainApp;
import com.gestionmedicale.service.StockService;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.DateUtils;
import com.gestionmedicale.utils.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/**
 * Contrôleur principal de l'application.
 * Gère la navigation entre les pages et la sidebar.
 */
public class MainController {

    @FXML private StackPane rootPane;
    @FXML private StackPane contentPane;
    @FXML private Label alerteBadge;

    // Boutons de navigation
    @FXML private Button btnDashboard;
    @FXML private Button btnAlertes;
    @FXML private Button btnAccessoires;
    @FXML private Button btnEntrees;
    @FXML private Button btnSorties;
    @FXML private Button btnCategories;
    @FXML private Button btnFournisseurs;
    @FXML private Button btnServices;
    @FXML private Button btnRapports;
    @FXML private Button btnSauvegarde;
    @FXML private Button btnParametres;

    private Button activeButton;
    private final StockService stockService = new StockService();

    @FXML
    public void initialize() {
        // Masquer les boutons selon le rôle
        if (!SessionManager.getInstance().peutModifier()) {
            btnEntrees.setDisable(true);
            btnSorties.setDisable(true);
        }
        if (!SessionManager.getInstance().estAdmin()) {
            btnParametres.setDisable(true);
        }

        // Charger le tableau de bord par défaut
        naviguerVers("dashboard", btnDashboard, "📊 Tableau de bord");

        // Mettre à jour le badge d'alertes
        rafraichirBadgeAlertes();
    }

    @FXML
    private void navigate(javafx.event.ActionEvent event) {
        Button btn = (Button) event.getSource();
        String page = (String) btn.getUserData();
        String titre = switch (page) {
            case "dashboard"     -> "📊 Tableau de bord";
            case "alertes"       -> "🔔 Alertes";
            case "accessoires"   -> "💊 Gestion des Médicaments";
            case "entrees_stock" -> "📥 Entrées de Stock";
            case "sorties_stock" -> "📤 Sorties de Stock";
            case "categories"    -> "🏷️ Catégories";
            case "fournisseurs"  -> "🏭 Fournisseurs";
            case "services"      -> "🏨 Services";
            case "rapports"      -> "📄 Rapports";
            case "sauvegarde"    -> "💾 Sauvegarde";
            case "parametres"    -> "⚙️ Paramètres";
            default              -> page;
        };
        naviguerVers(page, btn, titre);
    }

    private void naviguerVers(String page, Button btn, String titre) {
        try {
            Node view = FXMLLoader.load(
                Objects.requireNonNull(getClass().getResource("/com/gestionmedicale/fxml/" + page + ".fxml"))
            );

            // Animation de transition
            view.setOpacity(0);
            contentPane.getChildren().setAll(view);
            javafx.animation.FadeTransition ft =
                new javafx.animation.FadeTransition(javafx.util.Duration.millis(200), view);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();

            // Style du bouton actif
            if (activeButton != null) {
                activeButton.getStyleClass().remove("nav-btn-active");
            }
            if (btn != null) {
                btn.getStyleClass().add("nav-btn-active");
                activeButton = btn;
            }

            // Rafraîchir le badge des alertes après navigation
            if (!"alertes".equals(page)) {
                rafraichirBadgeAlertes();
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlerteUtils.afficherErreur("Erreur de navigation",
                "Impossible de charger la page '" + page + "' : " + e.getMessage());
        }
    }

    private void rafraichirBadgeAlertes() {
        new Thread(() -> {
            try {
                int nb = stockService.getNombreAlertes();
                Platform.runLater(() -> {
                    if (nb > 0) {
                        alerteBadge.setText(String.valueOf(nb));
                        alerteBadge.setVisible(true);
                    } else {
                        alerteBadge.setVisible(false);
                    }
                });
            } catch (Exception ignored) {}
        }).start();
    }

    @FXML
    private void handleDeconnexion() {
        boolean confirme = AlerteUtils.confirmer("Déconnexion",
            "Voulez-vous vraiment vous déconnecter ?");
        if (confirme) {
            try {
                MainApp.showLoginWindow();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /** Permet aux autres contrôleurs de rafraîchir le badge */
    public void refreshAlerteBadge() {
        rafraichirBadgeAlertes();
    }
}
