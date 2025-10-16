package com.familygrocery.scenes;

import com.familygrocery.DatabaseHelper;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FamilyScene {
    private Scene scene;

    public FamilyScene(Stage primaryStage, DatabaseHelper dbHelper, ObservableList<String> stylesheets) {
        
        Label title = new Label("Family Access");
        title.getStyleClass().add("header-title");
        
        Label codeLabel = new Label("Family Access Code:");
        codeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #333;");
        
        Label accessCodeDisplay = new Label("FMLYCD-1"); // Mock Code
        accessCodeDisplay.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 10px; -fx-border-color: #4CAF50; -fx-border-width: 2px; -fx-border-radius: 6px;");
        
        Label instructionLabel = new Label("Share this code with up to 5 family members to join the shared list.");
        instructionLabel.setStyle("-fx-text-fill: #757575; -fx-alignment: center;");
        instructionLabel.setWrapText(true);
        instructionLabel.setMaxWidth(300);
        
        Button backButton = new Button("Back to Login");
        backButton.setStyle("-fx-background-color: #757575; -fx-text-fill: white; -fx-background-radius: 8px; -fx-padding: 10px 20px;");

        backButton.setOnAction(e -> {
             LoginScene loginScene = new LoginScene(primaryStage, dbHelper);
             // Ensure stylesheet is transferred back
             loginScene.getScene().getStylesheets().addAll(stylesheets);
             primaryStage.setScene(loginScene.getScene());
        });

        VBox layout = new VBox(25, 
            title, 
            codeLabel, 
            accessCodeDisplay, 
            instructionLabel, 
            new Separator(), 
            backButton
        );
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.getStyleClass().add("scene-background");
        
        this.scene = new Scene(layout, 400, 500);
        this.scene.getStylesheets().addAll(stylesheets);
    }
    
    public Scene getScene() {
        return scene;
    }
}
