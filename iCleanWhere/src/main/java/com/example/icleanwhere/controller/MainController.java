package com.example.icleanwhere.controller;

import com.example.icleanwhere.data.DataStore;
import com.example.icleanwhere.model.Personnel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private VBox personnelListContainer;
    @FXML private Label personnelBadge;
    @FXML private Label infoLabel;

    private List<Personnel> allPersonnel;
    private String currentFilter = null;

    @FXML
    public void initialize() {
        allPersonnel = DataStore.getPersonnelList();
        displayPersonnelList(allPersonnel);
    }

    private void displayPersonnelList(List<Personnel> personnelList) {
        personnelListContainer.getChildren().clear();
        personnelBadge.setText(personnelList.size() + " personnel on campus");
        if (personnelList.isEmpty()) {
            Label emptyLabel = new Label("No personnel found at this location.");
            emptyLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 10;");
            emptyLabel.setWrapText(true);
            personnelListContainer.getChildren().add(emptyLabel);
            return;
        }
        for (Personnel p : personnelList) {
            VBox item = new VBox();
            item.getStyleClass().add("personnel-item");
            Label nameLabel = new Label(p.getName());
            nameLabel.getStyleClass().add("personnel-name");
            nameLabel.setWrapText(true);
            Label locLabel = new Label("📍 " + p.getLocation());
            locLabel.getStyleClass().add("personnel-location");
            locLabel.setWrapText(true);
            item.getChildren().addAll(nameLabel, locLabel);
            personnelListContainer.getChildren().add(item);
        }
    }

    @FXML
    public void filterByLocation(MouseEvent event) {
        Node source = (Node) event.getSource();
        String building = null;

        // Traverse up to find the VBox marker
        while (source != null && !(source instanceof VBox && source.getStyleClass().contains("map-marker"))) {
            source = source.getParent();
        }

        if (source instanceof VBox) {
            VBox marker = (VBox) source;
            if (marker.getChildren().size() > 1 && marker.getChildren().get(1) instanceof Label) {
                building = ((Label) marker.getChildren().get(1)).getText();
            }
        }

        if (building != null && !building.isEmpty()) {
            final String filterBuilding = building;
            currentFilter = filterBuilding;
            infoLabel.setText("Showing personnel at " + filterBuilding + " (click Reset Filter to clear)");
            List<Personnel> filtered = allPersonnel.stream()
                    .filter(p -> p.getLocation().equalsIgnoreCase(filterBuilding))
                    .collect(Collectors.toList());
            displayPersonnelList(filtered);
        } else {
            System.err.println("Could not determine building from click source: " + event.getSource());
        }
    }

    @FXML
    public void resetFilter(ActionEvent event) {
        currentFilter = null;
        infoLabel.setText("Click on any marker on the map to filter personnel by location.");
        displayPersonnelList(allPersonnel);
    }

    @FXML
    public void switchToPersonnelScene(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/com/example/icleanwhere/fxml/personnel.fxml");
            if (fxmlUrl == null) {
                System.err.println("ERROR: personnel.fxml not found!");
                return;
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            // CSS is already inside personnel.fxml – no need to add
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}