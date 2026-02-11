package controllers;

import entities.Betail;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import services.BetailService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Contrôleur pour une carte d'animal individuelle
 * Gère l'affichage des informations et les actions (éditer, supprimer, voir
 * santé)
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
    private BetailListController parentController;
    private BetailService betailService;

    public BetailCardController() {
        betailService = new BetailService();
    }

    /**
     * Initialise la carte avec les données de l'animal
     * 
     * @param animal           L'animal à afficher
     * @param parentController Le contrôleur parent pour rafraîchir la liste
     */
    public void setData(Betail animal, BetailListController parentController) {
        this.animal = animal;
        this.parentController = parentController;
        displayAnimalData();
    }

    /**
     * Affiche les données de l'animal dans la carte
     */
    private void displayAnimalData() {
        animalType.setText(animal.getType() + " #" + animal.getId_betail());
        animalSexe.setText(animal.getSexe());
        animalRace.setText(animal.getRace());
        animalAge.setText(animal.getAge() + " ans");
        animalPoids.setText(animal.getPoids() + " kg");
        animalEtat.setText(animal.getEtat_sante());
        animalParcelle.setText("Parcelle " + animal.getParcelle_id());

        // Couleur selon l'état de santé
        switch (animal.getEtat_sante().toLowerCase()) {
            case "bon":
            case "excellent":
                animalEtat.setStyle("-fx-font-size: 11; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "moyen":
            case "acceptable":
                animalEtat.setStyle("-fx-font-size: 11; -fx-text-fill: #f39c12; -fx-font-weight: bold;");
                break;
            case "mauvais":
            case "critique":
                animalEtat.setStyle("-fx-font-size: 11; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
            default:
                animalEtat.setStyle("-fx-font-size: 11; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        }

        // Couleur du sexe
        if (animal.getSexe().equalsIgnoreCase("Mâle")) {
            animalSexe.setStyle(
                    "-fx-font-size: 12; -fx-padding: 4 8; -fx-background-color: #3498db; -fx-text-fill: white; -fx-border-radius: 4;");
        } else {
            animalSexe.setStyle(
                    "-fx-font-size: 12; -fx-padding: 4 8; -fx-background-color: #e91e63; -fx-text-fill: white; -fx-border-radius: 4;");
        }
    }

    /**
     * Édite l'animal
     */
    @FXML
    private void editAnimal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_form.fxml"));
            Node formNode = loader.load();
            BetailFormController formController = loader.getController();
            formController.setAnimal(animal);
            formController.setOnSaveCallback(() -> {
                if (parentController != null) {
                    parentController.refreshList();
                }
            });

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Modifier l'Animal #" + animal.getId_betail());
            dialog.getDialogPane().setContent(formNode);
            dialog.getDialogPane().getButtonTypes().clear();
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            showError("Impossible d'ouvrir le formulaire d'édition.");
        }
    }

    /**
     * Supprime l'animal après confirmation
     */
    @FXML
    private void deleteAnimal() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer l'animal #" + animal.getId_betail() + " ?");
        confirmation.setContentText("Type: " + animal.getType() + "\nRace: " + animal.getRace() +
                "\n\nCette action est irréversible.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                betailService.supprimer(animal.getId_betail());
                System.out.println("✅ Animal #" + animal.getId_betail() + " supprimé avec succès");

                if (parentController != null) {
                    parentController.refreshList();
                }

                showSuccess("Animal supprimé avec succès !");
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
                showError("Impossible de supprimer l'animal.\n\n" + e.getMessage());
            }
        }
    }

    /**
     * Affiche le suivi de santé de l'animal
     */
    @FXML
    private void viewHealth() {
        // TODO: Implémenter la vue du suivi de santé
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Suivi de Santé");
        info.setHeaderText("Suivi de santé pour " + animal.getType() + " #" + animal.getId_betail());
        info.setContentText("Fonctionnalité en cours de développement...");
        info.showAndWait();
    }

    /**
     * Affiche le menu contextuel
     */
    @FXML
    private void showMenu() {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = new MenuItem("✏️ Éditer");
        editItem.setOnAction(e -> editAnimal());

        MenuItem deleteItem = new MenuItem("🗑️ Supprimer");
        deleteItem.setOnAction(e -> deleteAnimal());

        MenuItem healthItem = new MenuItem("🏥 Voir Santé");
        healthItem.setOnAction(e -> viewHealth());

        menu.getItems().addAll(editItem, deleteItem, new SeparatorMenuItem(), healthItem);
        menu.show(editBtn.getScene().getWindow(),
                editBtn.localToScreen(editBtn.getBoundsInLocal()).getMinX(),
                editBtn.localToScreen(editBtn.getBoundsInLocal()).getMaxY());
    }

    /**
     * Affiche un message d'erreur
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche un message de succès
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
