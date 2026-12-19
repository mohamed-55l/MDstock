package com.gestionmedicale.controller;

import com.gestionmedicale.MainApp;
import com.gestionmedicale.model.Utilisateur;
import com.gestionmedicale.service.AuthService;
import com.gestionmedicale.utils.AlerteUtils;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Contrôleur de la fenêtre de connexion.
 */
public class LoginController {

    @FXML private StackPane rootPane;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        // Pré-remplir pour la démo
        emailField.setText("admin@medical.com");
        passwordField.setText("123");

        // Animation d'entrée
        Platform.runLater(() -> {
            FadeTransition ft = new FadeTransition(Duration.millis(600), rootPane);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();
        });

        // Validation en temps réel
        emailField.textProperty().addListener((obs, old, val) -> clearError());
        passwordField.textProperty().addListener((obs, old, val) -> clearError());
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String motDePasse = passwordField.getText();

        if (email.isEmpty() || motDePasse.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("⏳  Connexion en cours...");

        // Authentification
        new Thread(() -> {
            try {
                Utilisateur u = authService.connecter(email, motDePasse);
                Platform.runLater(() -> {
                    if (u != null) {
                        // Animation de sortie + navigation
                        FadeTransition ft = new FadeTransition(Duration.millis(300), rootPane);
                        ft.setFromValue(1.0);
                        ft.setToValue(0.0);
                        ft.setOnFinished(e -> {
                            try {
                                MainApp.showMainWindow();
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                AlerteUtils.afficherErreur("Erreur", "Impossible d'ouvrir l'application : " + ex.getMessage());
                            }
                        });
                        ft.play();
                    } else {
                        afficherErreur("Email ou mot de passe incorrect. Vérifiez vos identifiants.");
                        passwordField.clear();
                        loginButton.setDisable(false);
                        loginButton.setText("🔐  Se connecter");
                        // Secouer le champ
                        shakeField(passwordField);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    afficherErreur("Erreur de connexion : " + ex.getMessage());
                    loginButton.setDisable(false);
                    loginButton.setText("🔐  Se connecter");
                });
            }
        }).start();
    }

    private void afficherErreur(String msg) {
        errorLabel.setText("⚠️  " + msg);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
    }

    /** Micro-animation de secousse sur un nœud */
    private void shakeField(javafx.scene.Node node) {
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(Duration.millis(80), node);
        tt.setFromX(0);
        tt.setByX(8);
        tt.setCycleCount(4);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }
}
