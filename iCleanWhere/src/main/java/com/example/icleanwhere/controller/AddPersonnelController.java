package com.example.icleanwhere.controller;

import com.example.icleanwhere.data.DataStore;
import com.example.icleanwhere.model.Personnel;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;

public class AddPersonnelController {
    @FXML private TextField nameField;
    @FXML private ComboBox<String> locationCombo;
    @FXML private TextField startTimeField;
    @FXML private RadioButton startAm;
    @FXML private RadioButton startPm;
    @FXML private TextField endTimeField;
    @FXML private RadioButton endAm;
    @FXML private RadioButton endPm;
    @FXML private TextField extensionField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TextArea descriptionArea;

    private Runnable onSaveCallback;

    // Complete list of all campus locations (matches map markers)
    private static final List<String> ALL_LOCATIONS = Arrays.asList(
            "PTC", "CSDL/ITS", "OP", "FVR", "BS", "CHS",
            "CMA", "Forest", "SP", "GYM", "MBA", "RS"
    );

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @FXML
    public void initialize() {
        // Status combo
        statusCombo.setItems(FXCollections.observableArrayList("Available", "Busy"));
        statusCombo.getSelectionModel().selectFirst();

        // Location combo - use fixed list of all campus locations
        locationCombo.setItems(FXCollections.observableArrayList(ALL_LOCATIONS));
        locationCombo.getSelectionModel().selectFirst();

        // Default shift values
        startTimeField.setText("7:30");
        endTimeField.setText("6:00");
        startAm.setSelected(true);
        endPm.setSelected(true);
    }

    private String getShiftString() {
        String start = startTimeField.getText().trim();
        String startAp = startAm.isSelected() ? "AM" : "PM";
        String end = endTimeField.getText().trim();
        String endAp = endAm.isSelected() ? "AM" : "PM";
        return String.format("%s %s - %s %s", start, startAp, end, endAp);
    }

    @FXML
    public void savePersonnel(ActionEvent event) {
        if (nameField.getText().trim().isEmpty()) {
            System.err.println("Name cannot be empty");
            return;
        }
        Personnel newPersonnel = new Personnel(
                nameField.getText().trim(),
                locationCombo.getValue(),
                getShiftString(),
                extensionField.getText(),
                descriptionArea.getText(),
                statusCombo.getValue()
        );
        DataStore.addPersonnel(newPersonnel);
        if (onSaveCallback != null) onSaveCallback.run();
        closeWindow();
    }

    @FXML
    public void cancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}