package com.gestionmedicale;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.utils.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Point d'entrée principal de l'application JavaFX.
 * Initialise la base de données et affiche la fenêtre de connexion.
 */
public class MainApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Initialisation de la base de données SQLite
        DatabaseManager.getInstance().initialize();

        // Chargement de la vue de connexion
        Parent root = FXMLLoader.load(
            Objects.requireNonNull(getClass().getResource("/com/gestionmedicale/fxml/login.fxml"))
        );

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
            Objects.requireNonNull(getClass().getResource("/com/gestionmedicale/css/login.css")).toExternalForm()
        );

        stage.setTitle("MDstock — Connexion");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();

        // Icône de l'application
        try {
            stage.getIcons().add(new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/com/gestionmedicale/images/logo.png"))
            ));
        } catch (Exception ignored) {}

        stage.show();
    }

    /**
     * Navigue vers l'écran principal après connexion.
     */
    public static void showMainWindow() throws Exception {
        FXMLLoader loader = new FXMLLoader(
            MainApp.class.getResource("/com/gestionmedicale/fxml/main.fxml")
        );
        Parent root = loader.load();

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(
            Objects.requireNonNull(MainApp.class.getResource("/com/gestionmedicale/css/main.css")).toExternalForm()
        );

        primaryStage.setTitle("MDstock — "
            + SessionManager.getInstance().getUtilisateurConnecte().getPrenom()
            + " " + SessionManager.getInstance().getUtilisateurConnecte().getNom());
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.centerOnScreen();
    }

    /**
     * Retourne à l'écran de connexion après déconnexion.
     */
    public static void showLoginWindow() throws Exception {
        SessionManager.getInstance().deconnecter();

        Parent root = FXMLLoader.load(
            Objects.requireNonNull(MainApp.class.getResource("/com/gestionmedicale/fxml/login.fxml"))
        );
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
            Objects.requireNonNull(MainApp.class.getResource("/com/gestionmedicale/css/login.css")).toExternalForm()
        );

        primaryStage.setTitle("MDstock — Connexion");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    @Override
    public void stop() throws Exception {
        DatabaseManager.getInstance().close();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
