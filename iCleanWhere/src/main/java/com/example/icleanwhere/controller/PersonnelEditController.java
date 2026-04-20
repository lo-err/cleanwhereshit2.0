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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PersonnelEditController {
    @FXML private TextField nameField;
    @FXML private ComboBox<String> locationCombo;
    @FXML private TextField startTimeField;
    @FXML private RadioButton startAm;
    @FXML private RadioButton startPm;
    @FXML private TextField endTimeField;
    @FXML private RadioButton endAm;
    @FXML private RadioButton endPm;
    @FXML private TextField extensionField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> statusCombo;

    private Personnel originalPersonnel;
    private Runnable onSaveCallback;

    // Complete list of all campus locations (matches map markers)
    private static final List<String> ALL_LOCATIONS = Arrays.asList(
            "PTC", "CSDL/ITS", "OP", "FVR", "BS", "CHS",
            "CMA", "Forest", "SP", "GYM", "MBA", "RS"
    );

    public void setPersonnel(Personnel p) {
        this.originalPersonnel = p;
        nameField.setText(p.getName());
        locationCombo.setValue(p.getLocation());
        parseShiftString(p.getShift());
        extensionField.setText(p.getExtension());
        descriptionArea.setText(p.getDescription());
        statusCombo.setValue(p.getStatus());
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @FXML
    public void initialize() {
        statusCombo.setItems(FXCollections.observableArrayList("Available", "Busy"));

        // Location combo - use fixed list of all campus locations
        locationCombo.setItems(FXCollections.observableArrayList(ALL_LOCATIONS));
    }

    private void parseShiftString(String shift) {
        Pattern pattern = Pattern.compile("(\\d+:?\\d*)\\s*(AM|PM)\\s*-\\s*(\\d+:?\\d*)\\s*(AM|PM)", Pattern.CASE_INSENSITIVE);
        Matcher m = pattern.matcher(shift);
        if (m.find()) {
            startTimeField.setText(m.group(1));
            if (m.group(2).equalsIgnoreCase("AM")) startAm.setSelected(true);
            else startPm.setSelected(true);
            endTimeField.setText(m.group(3));
            if (m.group(4).equalsIgnoreCase("AM")) endAm.setSelected(true);
            else endPm.setSelected(true);
        } else {
            startTimeField.setText("7:30");
            endTimeField.setText("6:00");
            startAm.setSelected(true);
            endPm.setSelected(true);
        }
    }

    private String getShiftString() {
        String start = startTimeField.getText().trim();
        String startAp = startAm.isSelected() ? "AM" : "PM";
        String end = endTimeField.getText().trim();
        String endAp = endAm.isSelected() ? "AM" : "PM";
        return String.format("%s %s - %s %s", start, startAp, end, endAp);
    }

    @FXML
    public void saveChanges(ActionEvent event) {
        originalPersonnel.setName(nameField.getText());
        originalPersonnel.setLocation(locationCombo.getValue());
        originalPersonnel.setShift(getShiftString());
        originalPersonnel.setExtension(extensionField.getText());
        originalPersonnel.setDescription(descriptionArea.getText());
        originalPersonnel.setStatus(statusCombo.getValue());

        DataStore.updatePersonnel(originalPersonnel);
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