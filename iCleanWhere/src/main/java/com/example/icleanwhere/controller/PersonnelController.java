package com.example.icleanwhere.controller;

import com.example.icleanwhere.auth.Session;
import com.example.icleanwhere.data.DataStore;
import com.example.icleanwhere.model.Personnel;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PersonnelController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> locationCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private GridPane personnelGrid;
    @FXML private Button addPersonnelButton;

    private List<Personnel> allPersonnel;
    private List<Personnel> currentDisplayedList;

    // Complete list of all campus locations (matches map markers)
    private static final List<String> ALL_LOCATIONS = Arrays.asList(
            "PTC", "CSDL/ITS", "OP", "FVR", "BS", "CHS",
            "CMA", "Forest", "SP", "GYM", "MBA", "RS"
    );

    @FXML
    public void initialize() {
        allPersonnel = DataStore.getPersonnelList();

        // Location filter - use all campus locations
        List<String> locations = new ArrayList<>(ALL_LOCATIONS);
        locations.add(0, "All Locations");
        locationCombo.setItems(FXCollections.observableArrayList(locations));
        locationCombo.getSelectionModel().selectFirst();

        statusCombo.setItems(FXCollections.observableArrayList("All Statuses", "Available", "Busy"));
        statusCombo.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, val) -> applyFilters());
        locationCombo.valueProperty().addListener((obs, old, val) -> applyFilters());
        statusCombo.valueProperty().addListener((obs, old, val) -> applyFilters());

        if (!Session.isAdmin()) {
            addPersonnelButton.setVisible(false);
            addPersonnelButton.setManaged(false);
        }

        applyFilters();
    }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase();
        String location = locationCombo.getValue();
        String status = statusCombo.getValue();

        currentDisplayedList = allPersonnel.stream()
                .filter(p -> search.isEmpty() || p.getName().toLowerCase().contains(search) || p.getLocation().toLowerCase().contains(search))
                .filter(p -> location == null || location.equals("All Locations") || p.getLocation().equals(location))
                .filter(p -> status == null || status.equals("All Statuses") || p.getStatus().equals(status))
                .collect(Collectors.toList());

        displayPersonnelCards(currentDisplayedList);
    }

    private void displayPersonnelCards(List<Personnel> personnelList) {
        personnelGrid.getChildren().clear();
        int row = 0, col = 0;
        for (Personnel p : personnelList) {
            VBox card = createPersonnelCard(p);
            card.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
            personnelGrid.add(card, col, row);
            col++;
            if (col == 4) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createPersonnelCard(Personnel p) {
        VBox card = new VBox();
        card.getStyleClass().add("personnel-card");
        card.setSpacing(10);
        card.setPickOnBounds(true);
        card.setUserData(p);

        card.setOnMouseClicked(event -> openEditScene(p, card));

        HBox header = new HBox();
        header.setSpacing(15);
        Label nameLabel = new Label(p.getName());
        nameLabel.getStyleClass().add("personnel-name");

        String status = p.getStatus();
        if (status == null) status = "Available";
        Label statusBadge = new Label(status);
        statusBadge.getStyleClass().add(status.equals("Available") ? "status-badge-available" : "status-badge-busy");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        header.getChildren().addAll(nameLabel, spacer, statusBadge);

        Label locationLabel = new Label("📍 " + p.getLocation());
        locationLabel.getStyleClass().add("personnel-location");
        Label shiftLabel = new Label("⏰ " + p.getShift());
        shiftLabel.getStyleClass().add("personnel-location");
        Label extLabel = new Label("📞 Ext. " + p.getExtension());
        extLabel.getStyleClass().add("personnel-location");
        Label descLabel = new Label(p.getDescription());
        descLabel.setWrapText(true);
        descLabel.getStyleClass().add("personnel-description");

        card.getChildren().addAll(header, locationLabel, shiftLabel, extLabel, descLabel);
        return card;
    }

    private void openEditScene(Personnel p, VBox card) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/icleanwhere/fxml/personnel_edit.fxml"));
            Parent root = loader.load();

            PersonnelEditController editController = loader.getController();
            editController.setPersonnel(p);
            editController.setOnSaveCallback(() -> {
                allPersonnel = DataStore.getPersonnelList();
                applyFilters();
            });

            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(card.getScene().getWindow());
            dialog.setTitle("Edit Personnel");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open edit window: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void addNewPersonnel(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/icleanwhere/fxml/add_personnel.fxml"));
            Parent root = loader.load();

            AddPersonnelController controller = loader.getController();
            controller.setOnSaveCallback(() -> {
                allPersonnel = DataStore.getPersonnelList();
                applyFilters();
            });

            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(((Node) event.getSource()).getScene().getWindow());
            dialog.setTitle("Add New Personnel");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void switchToMainScene(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/icleanwhere/fxml/main.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}