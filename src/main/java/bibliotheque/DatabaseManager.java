package bibliotheque;

import java.sql.*;
import java.time.LocalDate;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:bibliotheque.db";
    private Connection connection;
    private static DatabaseManager instance;

    private DatabaseManager() {
        connecter();
        creerTables();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void connecter() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Connexion à la base de données établie.");
        } catch (SQLException e) {
            System.err.println("Erreur de connexion : " + e.getMessage());
        }
    }

    private void creerTables() {
        String sqlLivres = """
            CREATE TABLE IF NOT EXISTS livres (
                id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                isbn                TEXT NOT NULL UNIQUE,
                titre               TEXT NOT NULL,
                auteur              TEXT NOT NULL,
                genre               TEXT,
                annee               INTEGER,
                quantite_totale     INTEGER NOT NULL DEFAULT 1,
                quantite_disponible INTEGER NOT NULL DEFAULT 1
            );
        """;

        String sqlMembres = """
            CREATE TABLE IF NOT EXISTS membres (
                id               INTEGER PRIMARY KEY AUTOINCREMENT,
                nom              TEXT NOT NULL,
                prenom           TEXT NOT NULL,
                email            TEXT UNIQUE,
                telephone        TEXT,
                date_inscription TEXT NOT NULL,
                actif            INTEGER NOT NULL DEFAULT 1
            );
        """;

        String sqlEmprunts = """
            CREATE TABLE IF NOT EXISTS emprunts (
                id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                livre_id            INTEGER NOT NULL,
                membre_id           INTEGER NOT NULL,
                date_emprunt        TEXT NOT NULL,
                date_retour_prevue  TEXT NOT NULL,
                date_retour_reelle  TEXT,
                rendu               INTEGER NOT NULL DEFAULT 0,
                penalite            REAL DEFAULT 0.0,
                FOREIGN KEY (livre_id)  REFERENCES livres(id),
                FOREIGN KEY (membre_id) REFERENCES membres(id)
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sqlLivres);
            stmt.execute(sqlMembres);
            stmt.execute(sqlEmprunts);
        } catch (SQLException e) {
            System.err.println("Erreur création tables : " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void fermer() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion fermée.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur fermeture : " + e.getMessage());
        }
    }

    public static LocalDate toLocalDate(String s) {
        return (s == null || s.isBlank()) ? null : LocalDate.parse(s);
    }

    public static String fromLocalDate(LocalDate d) {
        return (d == null) ? null : d.toString();
    }
}
