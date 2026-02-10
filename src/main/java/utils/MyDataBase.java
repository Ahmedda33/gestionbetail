package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDataBase {
    // Instance unique de la classe (Singleton)
    private static MyDataBase instance;
    private Connection connection;

    // Configuration de la base de données
    private final String URL = "jdbc:mysql://localhost:3306/gestionbetail?autoReconnect=true";
    private final String USER = "root";
    private final String PASSWORD = "";

    // Constructeur privé pour empêcher l'instanciation directe
    private MyDataBase() {
        try {
            // Charger le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé !");

            // Établir la connexion
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connexion à MySQL établie !");

        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver MySQL non trouvé : " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion MySQL : " + e.getMessage());
        }
    }

    // Méthode publique statique pour obtenir l'instance unique
    public static MyDataBase getInstance() {
        if (instance == null) {
            instance = new MyDataBase();
        }
        return instance;
    }

    // Getter pour la connexion - avec vérification de la validité
    public Connection getConnection() {
        try {
            // Vérifier si la connexion est toujours valide
            if (connection != null && !connection.isClosed() && connection.isValid(2)) {
                return connection;
            }
            // Si la connexion est fermée, créer une nouvelle
            System.out.println("⚠️ Connexion perdue, reconnexion...");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Reconnexion à MySQL établie !");
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la vérification/reconnexion : " + e.getMessage());
        }
        return connection;
    }
}