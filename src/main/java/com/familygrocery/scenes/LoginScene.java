package com.familygrocery.scenes;

import com.familygrocery.DatabaseHelper;
import com.familygrocery.models.FamilyMember;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginScene {
    private Scene scene;
    private TextField emailField = new TextField();
    private PasswordField passwordOrCodeField = new PasswordField(); // Renamed to reflect wireframe
    private Button loginButton = new Button("LOGIN");

    public LoginScene(Stage primaryStage, DatabaseHelper dbHelper) {
        
        // Apply Style Classes
        loginButton.getStyleClass().add("primary-button");
        emailField.getStyleClass().add("text-field");
        passwordOrCodeField.getStyleClass().add("text-field");
        
        emailField.setPromptText("Email"); // Matches wireframe style
        passwordOrCodeField.setPromptText("password OR access code"); // Matches wireframe style
        
        Label title = new Label("My Family's Grocery List");
        title.getStyleClass().add("header-title");
        title.setStyle("-fx-text-fill: #333;");

        VBox layout = new VBox(25, 
            title,
            new Label("Email:"), emailField, 
            new Label("Password / Access Code:"), passwordOrCodeField, // Updated label
            loginButton
        );
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.getStyleClass().add("scene-background");
        
        this.scene = new Scene(layout, 380, 500);

        // Login Logic - Now handles both password and access code
        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String credential = passwordOrCodeField.getText();
            
            // This new method handles authentication for both types of credentials
            FamilyMember member = dbHelper.authenticateOrJoin(email, credential);
            
            if (member != null) {
                GroceryListScene mainScene = new GroceryListScene(primaryStage, dbHelper, member);
                
                // Ensure stylesheet is transferred to the new scene
                mainScene.getScene().getStylesheets().addAll(this.scene.getStylesheets());
                primaryStage.setScene(mainScene.getScene());
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid Email/Password or Access Code. Please try again.");
                alert.showAndWait();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }
}
