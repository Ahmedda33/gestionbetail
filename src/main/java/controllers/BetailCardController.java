package controllers;

import entities.Betail;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import services.BetailService;
import utils.UserSession;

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

    @FXML
    private Label healthIndicator;

    @FXML
    private CheckBox selectCheckbox;

    private Betail animal;
    private BetailListController parentController;

    public void setParentController(BetailListController controller) {
        this.parentController = controller;
    }

    private BetailService betailService;
    private dao.SuiviSanteDao suiviSanteDao;

    public BetailCardController() {
        betailService = new BetailService();
        suiviSanteDao = new dao.SuiviSanteDao();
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
        updateHealthIndicator();

        // Apply role-based restrictions
        applyRoleRestrictions();
    }

    /**
     * Applique les restrictions basées sur le rôle de l'utilisateur
     */
    private void applyRoleRestrictions() {
        UserSession session = UserSession.getInstance();

        if (session.isAdmin()) {
            // Hide edit and delete buttons for admin users (read-only access)
            if (editBtn != null) {
                editBtn.setVisible(false);
                editBtn.setManaged(false);
            }
            if (deleteBtn != null) {
                deleteBtn.setVisible(false);
                deleteBtn.setManaged(false);
            }
            // Keep the "View Health" button visible for admin users
        }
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
                    "-fx-font-size: 12; -fx-padding: 4 8; -fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 4; -fx-min-width: 60; -fx-alignment: center;");
        } else {
            animalSexe.setStyle(
                    "-fx-font-size: 12; -fx-padding: 4 8; -fx-background-color: #e91e63; -fx-text-fill: white; -fx-background-radius: 4; -fx-min-width: 60; -fx-alignment: center;");
        }

        // Update health indicator
        updateHealthIndicator();
    }

    /**
     * Met à jour l'indicateur de suivi de santé
     */
    private void updateHealthIndicator() {
        try {
            int healthRecordCount = suiviSanteDao.findByBetail(animal.getId_betail()).size();

            if (healthRecordCount == 0) {
                healthIndicator.setText("Aucun suivi de santé");
                healthIndicator.setStyle(
                        "-fx-font-size: 10; -fx-text-fill: #95a5a6; -fx-padding: 5; -fx-alignment: center; -fx-font-style: italic;");
            } else {
                healthIndicator.setText(healthRecordCount + " suivi(s) de santé enregistré(s)");
                healthIndicator.setStyle(
                        "-fx-font-size: 10; -fx-text-fill: #27ae60; -fx-padding: 5; -fx-alignment: center; -fx-font-weight: bold;");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des suivis de santé: " + e.getMessage());
            healthIndicator.setText("Erreur de chargement");
            healthIndicator
                    .setStyle("-fx-font-size: 10; -fx-text-fill: #e74c3c; -fx-padding: 5; -fx-alignment: center;");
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

            // Create a proper stage instead of a dialog
            javafx.stage.Stage dialog = new javafx.stage.Stage();
            dialog.setTitle("Modifier l'Animal");
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialog.setScene(new javafx.scene.Scene((javafx.scene.Parent) formNode));
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            e.printStackTrace();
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
        try {
            // Charger les suivis de santé pour cet animal
            java.util.List<entities.SuiviSante> healthRecords = suiviSanteDao.findByBetail(animal.getId_betail());

            if (healthRecords.isEmpty()) {
                UserSession session = UserSession.getInstance();

                if (session.isAdmin()) {
                    // Admin users can only view - show info that no records exist
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Suivi de Santé");
                    info.setHeaderText("Aucun suivi de santé pour " + animal.getType() + " #" + animal.getId_betail());
                    info.setContentText("Cet animal n'a pas encore de suivi de santé enregistré.");
                    info.showAndWait();
                } else {
                    // Normal users can create records - offer to create one
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Suivi de Santé");
                    info.setHeaderText("Aucun suivi de santé pour " + animal.getType() + " #" + animal.getId_betail());
                    info.setContentText(
                            "Cet animal n'a pas encore de suivi de santé enregistré.\\n\\nVoulez-vous en créer un maintenant ?");

                    ButtonType createButton = new ButtonType("Créer un suivi", ButtonBar.ButtonData.OK_DONE);
                    ButtonType cancelButton = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
                    info.getButtonTypes().setAll(createButton, cancelButton);

                    info.showAndWait().ifPresent(response -> {
                        if (response == createButton) {
                            openHealthForm(null);
                        }
                    });
                }
                return;
            }

            // Créer un dialog pour afficher l'historique
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Historique de Santé - " + animal.getType() + " #" + animal.getId_betail());
            dialog.setHeaderText(animal.getType() + " " + animal.getRace() + " - " + healthRecords.size()
                    + " suivi(s) enregistré(s)");

            // Créer le contenu du dialog
            javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(15);
            content.setStyle("-fx-padding: 20; -fx-background-color: #ecf0f1;");

            // Bouton pour ajouter un nouveau suivi
            javafx.scene.layout.HBox headerBox = new javafx.scene.layout.HBox(10);
            headerBox.setStyle("-fx-alignment: center-right; -fx-padding: 0 0 10 0;");
            Button addButton = new Button("➕ Ajouter un suivi");
            addButton.setStyle(
                    "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 8 15; -fx-font-weight: bold;");
            addButton.setOnAction(e -> {
                dialog.close();
                openHealthForm(null);
            });

            // Hide add button for admin users (read-only access)
            UserSession session = UserSession.getInstance();
            if (session.isAdmin()) {
                addButton.setVisible(false);
                addButton.setManaged(false);
            }

            headerBox.getChildren().add(addButton);
            content.getChildren().add(headerBox);

            // ScrollPane pour les cartes de suivi
            javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane();
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");

            javafx.scene.layout.VBox cardsContainer = new javafx.scene.layout.VBox(10);
            cardsContainer.setStyle("-fx-padding: 5;");

            // Trier par date décroissante (plus récent en premier)
            healthRecords.sort((a, b) -> b.getDate_suivi().compareTo(a.getDate_suivi()));

            // Charger chaque carte de suivi
            for (entities.SuiviSante suivi : healthRecords) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_card.fxml"));
                    Node card = loader.load();
                    SuiviSanteCardController cardController = loader.getController();
                    cardController.setData(suivi, null); // null car pas besoin de refresh dans ce contexte
                    cardsContainer.getChildren().add(card);
                } catch (IOException e) {
                    System.err.println("❌ Erreur lors du chargement de la carte de suivi : " + e.getMessage());
                }
            }

            scrollPane.setContent(cardsContainer);
            scrollPane.setPrefHeight(400);
            scrollPane.setPrefWidth(600);
            content.getChildren().add(scrollPane);

            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();

        } catch (java.sql.SQLException e) {
            System.err.println("❌ Erreur lors du chargement des suivis de santé : " + e.getMessage());
            showError("Impossible de charger l'historique de santé.\\n\\n" + e.getMessage());
        }
    }

    /**
     * Ouvre le formulaire de suivi de santé
     */
    private void openHealthForm(entities.SuiviSante suivi) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_form.fxml"));
            Node formNode = loader.load();
            SuiviSanteFormController formController = loader.getController();

            // Pré-remplir avec l'animal actuel
            formController.setAnimalId(animal.getId_betail());

            if (suivi != null) {
                formController.setSuivi(suivi);
            }

            formController.setOnSaveCallback(() -> {
                updateHealthIndicator();
                if (parentController != null) {
                    parentController.refreshList();
                }
            });

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle(suivi == null ? "Nouveau Suivi de Santé" : "Modifier Suivi de Santé");
            dialog.getDialogPane().setContent(formNode);
            dialog.getDialogPane().getButtonTypes().clear();
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            showError("Impossible d'ouvrir le formulaire de suivi de santé.");
        }
    }

    /**
     * Affiche le menu contextuel
     */
    @FXML
    private void showMenu() {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = new MenuItem("Éditer");
        editItem.setOnAction(e -> editAnimal());

        MenuItem deleteItem = new MenuItem("Supprimer");
        deleteItem.setOnAction(e -> deleteAnimal());

        MenuItem healthItem = new MenuItem("Voir Santé");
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

    /**
     * Gère le changement de sélection de la checkbox
     */
    @FXML
    private void onSelectionChanged() {
        if (parentController != null) {
            if (selectCheckbox.isSelected()) {
                parentController.addSelectedAnimal(animal.getId_betail());
            } else {
                parentController.removeSelectedAnimal(animal.getId_betail());
            }
        }
    }

    /**
     * Définit l'état de sélection de la checkbox
     */
    public void setSelected(boolean selected) {
        if (selectCheckbox != null) {
            selectCheckbox.setSelected(selected);
        }
    }
}
