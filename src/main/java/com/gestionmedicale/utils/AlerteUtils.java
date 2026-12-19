package com.gestionmedicale.utils;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Optional;

/**
 * Utilitaires d'affichage des alertes et notifications.
 * Fournit des dialogs stylisés et des notifications toast.
 */
public class AlerteUtils {

    private AlerteUtils() {}

    /** Affiche une boîte de dialogue d'erreur */
    public static void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styliserAlert(alert);
        alert.showAndWait();
    }

    /** Affiche une boîte de dialogue d'information */
    public static void afficherInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styliserAlert(alert);
        alert.showAndWait();
    }

    /** Affiche une boîte de dialogue d'avertissement */
    public static void afficherAvertissement(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styliserAlert(alert);
        alert.showAndWait();
    }

    /**
     * Affiche une boîte de confirmation.
     * @return true si l'utilisateur clique sur OK
     */
    public static boolean confirmer(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styliserAlert(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Affiche une notification toast en bas à droite de la fenêtre.
     * @param root    le StackPane racine de la scène
     * @param message le message à afficher
     * @param type    "success", "error", "warning", "info"
     */
    public static void afficherToast(StackPane root, String message, String type) {
        Platform.runLater(() -> {
            // Choisir l'icône et la couleur selon le type
            String icone = switch (type) {
                case "success" -> "✅";
                case "error"   -> "❌";
                case "warning" -> "⚠️";
                default        -> "ℹ️";
            };
            String couleur = switch (type) {
                case "success" -> "#2ecc71";
                case "error"   -> "#e74c3c";
                case "warning" -> "#f39c12";
                default        -> "#3498db";
            };

            // Créer le toast
            Label iconLabel = new Label(icone);
            iconLabel.setStyle("-fx-font-size: 16px;");

            Label msgLabel = new Label(message);
            msgLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
            msgLabel.setWrapText(true);
            msgLabel.setMaxWidth(280);

            HBox toast = new HBox(10, iconLabel, msgLabel);
            toast.setAlignment(Pos.CENTER_LEFT);
            toast.setPadding(new Insets(12, 20, 12, 15));
            toast.setStyle(
                "-fx-background-color: " + couleur + ";" +
                "-fx-background-radius: 8;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 4);"
            );
            toast.setMaxWidth(320);

            StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(toast, new Insets(0, 20, 30, 0));
            root.getChildren().add(toast);

            // Animation d'entrée (slide up)
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), toast);
            slideIn.setFromY(50);
            slideIn.setToY(0);

            // Animation de sortie (fade out après 3 secondes)
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), toast);
            fadeOut.setDelay(Duration.seconds(3));
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> root.getChildren().remove(toast));

            slideIn.play();
            fadeOut.play();
        });
    }

    /** Applique un style CSS de base aux dialogs JavaFX */
    private static void styliserAlert(Alert alert) {
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        try {
            alert.getDialogPane().getStylesheets().add(
                AlerteUtils.class.getResource("/com/gestionmedicale/css/main.css").toExternalForm()
            );
        } catch (Exception ignored) {}
    }

    /**
     * Marque un champ comme invalide (bordure rouge) ou valide (bordure normale).
     */
    public static void marquerChamp(javafx.scene.control.Control champ, boolean valide) {
        if (valide) {
            champ.setStyle("-fx-border-color: transparent; -fx-border-width: 0;");
        } else {
            champ.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 1.5; -fx-border-radius: 4;");
        }
    }
}
