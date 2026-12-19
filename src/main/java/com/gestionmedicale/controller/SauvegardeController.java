package com.gestionmedicale.controller;

import com.gestionmedicale.database.DatabaseManager;
import com.gestionmedicale.utils.AlerteUtils;
import com.gestionmedicale.utils.DateUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Contrôleur pour la sauvegarde et restauration de la base de données SQLite.
 */
public class SauvegardeController {

    @FXML private TextField sauvegardePathField;
    @FXML private TextField restaurationPathField;

    @FXML private Label lblCheminDB;
    @FXML private Label lblTailleDB;
    @FXML private Label lblDateModif;

    @FXML
    public void initialize() {
        actualiserInfoDB();
    }

    private void actualiserInfoDB() {
        File dbFile = new File(DatabaseManager.getInstance().getDbPath());
        if (dbFile.exists()) {
            lblCheminDB.setText(dbFile.getAbsolutePath());
            double tailleKo = dbFile.length() / 1024.0;
            if (tailleKo > 1024) {
                lblTailleDB.setText(String.format("%.2f Mo", tailleKo / 1024.0));
            } else {
                lblTailleDB.setText(String.format("%.2f Ko", tailleKo));
            }

            LocalDateTime dateModif = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(dbFile.lastModified()), ZoneId.systemDefault());
            lblDateModif.setText(dateModif.format(DateUtils.FMT_DATETIME));
        } else {
            lblCheminDB.setText("Fichier introuvable");
        }
    }

    @FXML
    private void handleActualiserInfo() {
        actualiserInfoDB();
        AlerteUtils.afficherInfo("Information", "Informations de la base de données actualisées.");
    }

    @FXML
    private void handleChoisirDossier() {
        DirectoryChooser dc = new DirectoryChooser();
        dc.setTitle("Choisir un dossier de destination pour la sauvegarde");
        File dir = dc.showDialog(sauvegardePathField.getScene().getWindow());
        if (dir != null) {
            sauvegardePathField.setText(dir.getAbsolutePath());
        }
    }

    @FXML
    private void handleSauvegarder() {
        String dirPath = sauvegardePathField.getText().trim();
        if (dirPath.isEmpty()) {
            AlerteUtils.afficherErreur("Validation", "Veuillez d'abord choisir un dossier de destination.");
            return;
        }

        File destDir = new File(dirPath);
        if (!destDir.exists() || !destDir.isDirectory()) {
            AlerteUtils.afficherErreur("Erreur", "Le dossier sélectionné n'existe pas.");
            return;
        }

        String fileName = "medical_backup_" + DateUtils.maintenant().replaceAll("[: ]", "_") + ".db";
        File destFile = new File(destDir, fileName);

        try {
            File srcFile = new File(DatabaseManager.getInstance().getDbPath());
            copierFichier(srcFile, destFile);
            AlerteUtils.afficherInfo("Sauvegarde Réussie",
                    "La base de données a été sauvegardée avec succès !\nFichier : " + destFile.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            AlerteUtils.afficherErreur("Erreur de sauvegarde", ex.getMessage());
        }
    }

    @FXML
    private void handleChoisirFichierRestauration() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Sélectionner un fichier de sauvegarde (.db)");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Base SQLite", "*.db"));
        File file = fc.showOpenDialog(restaurationPathField.getScene().getWindow());
        if (file != null) {
            restaurationPathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void handleRestaurer() {
        String filePath = restaurationPathField.getText().trim();
        if (filePath.isEmpty()) {
            AlerteUtils.afficherErreur("Validation", "Veuillez choisir un fichier de sauvegarde à restaurer.");
            return;
        }

        File srcFile = new File(filePath);
        if (!srcFile.exists() || !srcFile.isFile()) {
            AlerteUtils.afficherErreur("Erreur", "Le fichier de sauvegarde spécifié n'existe pas.");
            return;
        }

        boolean confirme = AlerteUtils.confirmer("⚠️ Confirmation de Restauration",
                "Êtes-vous SÛR de vouloir restaurer cette base de données ?\nToutes les données actuelles seront remplacées par celles de la sauvegarde.");
        if (!confirme) return;

        try {
            // Fermer la connexion SQLite
            DatabaseManager.getInstance().close();

            File targetFile = new File(DatabaseManager.getInstance().getDbPath());
            copierFichier(srcFile, targetFile);

            // Réinitialiser la connexion
            DatabaseManager.getInstance().initialize();

            actualiserInfoDB();
            AlerteUtils.afficherInfo("Restauration Réussie",
                    "La base de données a été restaurée avec succès !\nVeuillez naviguer dans l'application pour charger les données restaurées.");
        } catch (Exception ex) {
            ex.printStackTrace();
            AlerteUtils.afficherErreur("Erreur de Restauration", ex.getMessage());
        }
    }

    private void copierFichier(File source, File dest) throws Exception {
        try (FileInputStream is = new FileInputStream(source);
             FileOutputStream os = new FileOutputStream(dest);
             FileChannel inChannel = is.getChannel();
             FileChannel outChannel = os.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }
}
