package controllers;

import entities.Betail;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseEvent;
import services.BetailService;

import java.sql.SQLException;

/**
 * Contrôleur pour une carte individuelle de Betail
 * Affiche les détails d'un animal et gère les actions (édition, suppression, santé)
 */
public class BetailCardController {

    @FXML
    private Label animalType;

    @FXML
    private Label animalSexe;

    @FXML
    private Label animalRace;

    @FXML
    private Label animalAge;

    @FXML
    private Label animalPoids;

    @FXML
    private Label animalEtat;

    @FXML
    private Label animalParcelle;

    @FXML
    private Button editBtn;

    @FXML
    private Button deleteBtn;

    @FXML
    private Button healthBtn;

    private Betail animal;
    private BetailListController listController;
    private BetailService betailService;

    @FXML
    public void initialize() {
        betailService = new BetailService();
    }

    /**
     * Initialise la carte avec les données d'un animal
     */
    public void setData(Betail animal, BetailListController listController) {
        this.animal = animal;
        this.listController = listController;

        // Afficher les détails
        animalType.setText(animal.getType() + " #" + animal.getId_betail());
        animalSexe.setText(animal.getSexe());
        animalRace.setText(animal.getRace());
        animalAge.setText(animal.getAge() + " ans");
        animalPoids.setText(String.format("%.1f kg", animal.getPoids()));
        animalEtat.setText(animal.getEtat_sante());
        animalParcelle.setText("Parcelle " + animal.getParcelle_id());

        // Personnaliser la couleur en fonction de l'état de santé
        String etatSante = animal.getEtat_sante();
        switch (etatSante) {
            case "Excellent":
                animalEtat.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "Bon":
                animalEtat.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
                break;
            case "Moyen":
                animalEtat.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                break;
            case "Mauvais":
                animalEtat.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
        }
    }

    /**
     * Édite l'animal
     */
    @FXML
    public void editAnimal() {
        System.out.println("Édition de l'animal : " + animal.getId_betail());
        // À implémenter avec le formulaire
    }

    /**
     * Supprime l'animal
     */
    @FXML
    public void deleteAnimal() {
        System.out.println("Suppression de l'animal : " + animal.getId_betail());
        new Thread(() -> {
            try {
                betailService.supprimer(animal.getId_betail());
                if (listController != null) {
                    listController.refreshList();
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
            }
        }).start();
    }

    /**
     * Affiche l'historique de santé de l'animal
     */
    @FXML
    public void viewHealth() {
        System.out.println("Affichage de la santé de l'animal : " + animal.getId_betail());
        // À implémenter avec la vue de suivi
    }

    /**
     * Affiche un menu d'options
     */
    @FXML
    public void showMenu() {
        System.out.println("Menu pour l'animal : " + animal.getId_betail());
    }
}
