package controllers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import utils.MyDataBase;

/**
 * Classe principale de l'application JavaFX
 * Lance l'interface utilisateur du système de gestion du bétail
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialiser la connexion à la base de données
        MyDataBase.getInstance();

        // Charger la vue principale
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
        BorderPane root = loader.load();

        // Créer la scène
        Scene scene = new Scene(root, 1200, 700);
        
        // Charger le stylesheet
        String cssResource = getClass().getResource("/css/styles.css").toExternalForm();
        scene.getStylesheets().add(cssResource);
        
        // Configurer la fenêtre
        primaryStage.setTitle("Gestion Bétail - Système de Gestion des Animaux");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Afficher un message de démarrage
        System.out.println("✅ Application lancée avec succès !");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
