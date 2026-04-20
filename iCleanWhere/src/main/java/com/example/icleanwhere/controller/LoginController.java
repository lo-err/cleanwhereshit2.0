package com.example.icleanwhere.controller;

import com.example.icleanwhere.auth.AuthService;
import com.example.icleanwhere.auth.Session;
import com.example.icleanwhere.iCleanApplication;
import com.example.icleanwhere.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private Label loginError;

    private Stage loginStage;

    public void setLoginStage(Stage stage) {
        this.loginStage = stage;
    }

    @FXML
    public void handleLogin() {
        String email = loginEmail.getText().trim();
        String password = loginPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            loginError.setText("Please enter email and password");
            return;
        }

        User user = AuthService.login(email, password);
        if (user != null) {
            Session.setCurrentUser(user);
            try {
                iCleanApplication app = new iCleanApplication();
                Stage mainStage = new Stage();
                app.start(mainStage);
                loginStage.close();
            } catch (Exception e) {
                loginError.setText("Error launching application");
                e.printStackTrace();
            }
        } else {
            loginError.setText("Invalid email or password");
        }
    }

    @FXML
    public void openSignUpDialog() {
        try {
            // Create a simple signup dialog
            Stage dialog = new Stage();
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initOwner(loginStage);
            dialog.setTitle("Create Account");

            VBox root = new VBox(15);
            root.setStyle("-fx-padding: 20; -fx-background-color: #f4f7fc; -fx-alignment: center;");

            TextField emailField = new TextField();
            emailField.setPromptText("Email");
            emailField.setPrefWidth(250);

            PasswordField passField = new PasswordField();
            passField.setPromptText("Password");

            PasswordField confirmField = new PasswordField();
            confirmField.setPromptText("Confirm Password");

            Label errorLabel = new Label();
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

            Button signUpBtn = new Button("Sign Up");
            signUpBtn.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-padding: 8 20;");
            signUpBtn.setOnAction(e -> {
                String email = emailField.getText().trim();
                String pass = passField.getText();
                String confirm = confirmField.getText();

                if (email.isEmpty() || pass.isEmpty()) {
                    errorLabel.setText("Email and password required");
                    return;
                }
                if (!pass.equals(confirm)) {
                    errorLabel.setText("Passwords do not match");
                    return;
                }
                if (pass.length() < 4) {
                    errorLabel.setText("Password too short (min 4 chars)");
                    return;
                }

                boolean isFirst = AuthService.isFirstUser();
                String role = isFirst ? "admin" : "viewer";
                boolean success = AuthService.signUp(email, pass, role);
                if (success) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Account created! Please sign in.");
                    alert.showAndWait();
                    dialog.close();
                } else {
                    errorLabel.setText("Email already exists");
                }
            });

            Button cancelBtn = new Button("Cancel");
            cancelBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 20;");
            cancelBtn.setOnAction(e -> dialog.close());

            root.getChildren().addAll(
                    new Label("Create New Account") {{
                        setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                    }},
                    emailField, passField, confirmField, errorLabel,
                    new javafx.scene.layout.HBox(10, signUpBtn, cancelBtn) {{
                        setAlignment(javafx.geometry.Pos.CENTER);
                    }}
            );

            Scene scene = new Scene(root, 320, 350);
            dialog.setScene(scene);
            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}