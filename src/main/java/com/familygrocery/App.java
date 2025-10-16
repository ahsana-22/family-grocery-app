package com.familygrocery;

import com.familygrocery.scenes.LoginScene;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    private DatabaseHelper dbHelper;
    private static final int INITIAL_FAMILY_ID = 1;

    @Override
    public void start(Stage primaryStage) {
        dbHelper = new DatabaseHelper();
        
        dbHelper.initializeDatabase();
        dbHelper.insertPredefinedItems(INITIAL_FAMILY_ID); 
        
        LoginScene loginScene = new LoginScene(primaryStage, dbHelper);
        
        // Load the external stylesheet globally
        String css = getClass().getResource("/style.css").toExternalForm();
        loginScene.getScene().getStylesheets().add(css);
        
        primaryStage.setScene(loginScene.getScene());
        primaryStage.setTitle("Smart Family Grocery App");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}