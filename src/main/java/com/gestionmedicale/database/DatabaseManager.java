package com.gestionmedicale.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire de base de données SQLite.
 * Singleton qui gère la connexion et l'initialisation des tables.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;

    // Le fichier medical.db sera créé dans le répertoire de l'application
    private static final String DB_PATH = System.getProperty("user.dir") + File.separator + "medical.db";
    private static final String DB_URL  = "jdbc:sqlite:" + DB_PATH;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Initialise la connexion SQLite et crée les tables si elles n'existent pas.
     */
    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);

            // Activer les clés étrangères
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
                stmt.execute("PRAGMA journal_mode = WAL;");
            }

            createTables();
            insertDonneesInitiales();

            System.out.println("✅ Base de données initialisée : " + DB_PATH);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de données : " + e.getMessage(), e);
        }
    }

    /**
     * Création de toutes les tables SQLite.
     */
    private void createTables() throws SQLException {
        String[] tables = {

            // Table utilisateurs
            """
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                nom             TEXT NOT NULL,
                prenom          TEXT,
                email           TEXT UNIQUE NOT NULL,
                mot_de_passe    TEXT NOT NULL,
                role            TEXT CHECK(role IN ('ADMIN','MAGASINIER','CONSULTATION')) DEFAULT 'CONSULTATION',
                actif           INTEGER DEFAULT 1,
                date_creation   TEXT DEFAULT (datetime('now','localtime'))
            )
            """,

            // Table catégories
            """
            CREATE TABLE IF NOT EXISTS categories (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nom         TEXT UNIQUE NOT NULL,
                description TEXT
            )
            """,

            // Table fournisseurs
            """
            CREATE TABLE IF NOT EXISTS fournisseurs (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nom         TEXT NOT NULL,
                telephone   TEXT,
                email       TEXT,
                adresse     TEXT,
                responsable TEXT
            )
            """,

            // Table services
            """
            CREATE TABLE IF NOT EXISTS services (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                nom         TEXT UNIQUE NOT NULL,
                description TEXT
            )
            """,

            // Table accessoires
            """
            CREATE TABLE IF NOT EXISTS accessoires (
                id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                reference           TEXT UNIQUE NOT NULL,
                nom                 TEXT NOT NULL,
                categorie_id        INTEGER REFERENCES categories(id) ON DELETE SET NULL,
                marque              TEXT,
                description         TEXT,
                quantite_actuelle   INTEGER DEFAULT 0,
                quantite_minimale   INTEGER DEFAULT 10,
                prix_unitaire       REAL DEFAULT 0.0,
                date_expiration     TEXT,
                emplacement         TEXT,
                code_barres         TEXT,
                photo_path          TEXT,
                date_creation       TEXT DEFAULT (datetime('now','localtime'))
            )
            """,

            // Table entrées de stock
            """
            CREATE TABLE IF NOT EXISTS entrees_stock (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                accessoire_id   INTEGER NOT NULL REFERENCES accessoires(id) ON DELETE CASCADE,
                fournisseur_id  INTEGER REFERENCES fournisseurs(id) ON DELETE SET NULL,
                quantite        INTEGER NOT NULL CHECK(quantite > 0),
                prix            REAL DEFAULT 0.0,
                date_entree     TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                observation     TEXT,
                utilisateur_id  INTEGER REFERENCES utilisateurs(id) ON DELETE SET NULL
            )
            """,

            // Table sorties de stock
            """
            CREATE TABLE IF NOT EXISTS sorties_stock (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                accessoire_id   INTEGER NOT NULL REFERENCES accessoires(id) ON DELETE CASCADE,
                service_id      INTEGER REFERENCES services(id) ON DELETE SET NULL,
                quantite        INTEGER NOT NULL CHECK(quantite > 0),
                date_sortie     TEXT NOT NULL DEFAULT (datetime('now','localtime')),
                motif           TEXT,
                utilisateur_id  INTEGER REFERENCES utilisateurs(id) ON DELETE SET NULL
            )
            """
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : tables) {
                stmt.execute(sql.trim());
            }
        }
    }

    /**
     * Insère les données initiales (admin, catégories, services par défaut).
     */
    private void insertDonneesInitiales() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            // Utilisateur admin par défaut, créé uniquement au premier lancement
            // (mot de passe initial : 123, hashé SHA-256). INSERT OR IGNORE ne modifie
            // jamais un compte existant : un mot de passe changé par l'utilisateur est conservé.
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO utilisateurs (nom, prenom, email, mot_de_passe, role)
                VALUES ('Administrateur', 'Système', 'admin@medical.com',
                        'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3',
                        'ADMIN')
            """);

            // Catégories par défaut
            String[] categories = {"Gants", "Masques", "Seringues", "Compresses",
                                   "Cathéters", "Désinfectants", "Pansements", "Perfusion"};
            for (String cat : categories) {
                stmt.executeUpdate("INSERT OR IGNORE INTO categories (nom) VALUES ('" + cat + "')");
            }

            // Services par défaut
            String[] services = {"Urgences", "Bloc opératoire", "Réanimation",
                                 "Pédiatrie", "Cardiologie", "Pharmacie", "Chirurgie"};
            for (String svc : services) {
                stmt.executeUpdate("INSERT OR IGNORE INTO services (nom) VALUES ('" + svc + "')");
            }
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public String getDbPath() {
        return DB_PATH;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
