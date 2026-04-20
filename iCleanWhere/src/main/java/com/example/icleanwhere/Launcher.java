package com.example.icleanwhere;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher {
    public static void main(String[] args) {
        Application.launch(LoginApp.class, args);
    }

    public static class LoginApp extends Application {
        @Override
        public void start(Stage primaryStage) throws Exception {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/icleanwhere/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 850, 500);

            primaryStage.setTitle("iCleanWhere - Login");
            primaryStage.setScene(scene);
            primaryStage.show();

            com.example.icleanwhere.controller.LoginController controller = loader.getController();
            controller.setLoginStage(primaryStage);
        }
    }
}