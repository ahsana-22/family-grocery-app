package com.familygrocery.scenes;

import java.util.List;
import java.util.stream.Collectors;

import com.familygrocery.DatabaseHelper;
import com.familygrocery.models.FamilyMember;
import com.familygrocery.models.GroceryItem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GroceryListScene {
    private Scene scene;
    private final VBox itemList; // VBox to hold the list of items
    private final DatabaseHelper dbHelper;
    private final FamilyMember member;
    
    // Buttons for filtering
    private Button btnFull;
    private Button btnPending;
    private Button btnAvg;
    
    // Status constants for clarity: 2=Full (Green), 0=Pending/Out (Red), 1=Avg (Yellow)
    private static final int STATUS_FULL = 2;
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_AVG = 1;

    public GroceryListScene(Stage primaryStage, DatabaseHelper dbHelper, FamilyMember member) {
        this.dbHelper = dbHelper;
        this.member = member;
        
        // --- UI Setup ---
        Label title = new Label("My Family's Grocery List");
        title.getStyleClass().add("header-title");
        
        Label memberInfo = new Label("Logged in as: " + member.getName());
        memberInfo.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        
        VBox headerBox = new VBox(5, title, memberInfo);
        headerBox.getStyleClass().add("header-box");
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        // List Content VBox (where filtered items are placed)
        itemList = new VBox(10);
        itemList.setPadding(new Insets(10));
        
        ScrollPane scrollPane = new ScrollPane(itemList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scene-background");
        
        // --- Add Item Controls (Unchanged) ---
        TextField newItemField = new TextField();
        newItemField.getStyleClass().add("text-field");
        newItemField.setPromptText("Add new item...");
        
        Button addButton = new Button("Add");
        addButton.getStyleClass().add("primary-button");
        addButton.setStyle("-fx-min-width: 80px; -fx-padding: 8px 15px;");

        HBox addItemBox = new HBox(10, newItemField, addButton);
        addItemBox.setPadding(new Insets(10, 15, 10, 15));
        addItemBox.setAlignment(Pos.CENTER_LEFT);
        
        addButton.setOnAction(e -> {
            if (!newItemField.getText().trim().isEmpty()) {
                // Default new item to RED/PENDING status (0)
                GroceryItem newItem = new GroceryItem(0, member.getFamilyId(), newItemField.getText().trim(), STATUS_PENDING); 
                dbHelper.insertNewItem(newItem);
                
                // Refresh to show all items (or whatever the current filter is)
                loadItemsByStatus(-1); // -1 loads all
                newItemField.clear();
            }
        });
        
        // --- Filter Buttons (New Wireframe Requirement) ---
        btnFull = new Button("🟢 Full Item");
        btnPending = new Button("🔴 Pending Items");
        btnAvg = new Button("🟡 Avg Items");

        btnFull.getStyleClass().addAll("status-button", "status-green");
        btnPending.getStyleClass().addAll("status-button", "status-red");
        btnAvg.getStyleClass().addAll("status-button", "status-yellow");
        
        // Set initial style to show that ALL items are displayed
        setFilterButtonActive(-1); 
        
        // Filtering Logic
        btnFull.setOnAction(e -> loadItemsByStatus(STATUS_FULL));
        btnPending.setOnAction(e -> loadItemsByStatus(STATUS_PENDING));
        btnAvg.setOnAction(e -> loadItemsByStatus(STATUS_AVG));
        
        HBox filterBox = new HBox(10, btnFull, btnAvg, btnPending);
        filterBox.setAlignment(Pos.CENTER);
        filterBox.setPadding(new Insets(10, 15, 10, 15));
        
        // AI Assistant Button (Unchanged)
        Button aiAssistantButton = new Button("🤖 AI Recipe Helper");
        aiAssistantButton.getStyleClass().add("primary-button");
        aiAssistantButton.setStyle("-fx-min-width: 200px; -fx-background-color: #FF7043;"); 

        aiAssistantButton.setOnAction(e -> {
            AIAssistantScene aiScene = new AIAssistantScene(primaryStage, this);
            aiScene.getScene().getStylesheets().addAll(this.scene.getStylesheets());
            primaryStage.setScene(aiScene.getScene());
        });

        VBox controlsBox = new VBox(10, filterBox, addItemBox, aiAssistantButton);
        controlsBox.setAlignment(Pos.CENTER);
        
        VBox layout = new VBox(headerBox, scrollPane, controlsBox);
        this.scene = new Scene(layout, 450, 650);
        
        // Initial load of ALL items
        loadItemsByStatus(-1);
    }
    
    /** Filters the list and updates the UI based on the selected status. */
    private void loadItemsByStatus(int statusFilter) {
        List<GroceryItem> allItems = dbHelper.getAllItemsForFamily(member.getFamilyId());
        
        List<GroceryItem> filteredItems;
        if (statusFilter == -1) {
            // Load ALL items
            filteredItems = allItems;
        } else {
            // Filter by selected status
            filteredItems = allItems.stream()
                .filter(item -> item.getStatus() == statusFilter)
                .collect(Collectors.toList());
        }
        
        itemList.getChildren().clear();
        for (GroceryItem item : filteredItems) {
            HBox itemRow = createItemRow(item);
            itemList.getChildren().add(itemRow);
        }
        
        setFilterButtonActive(statusFilter);
    }

    /** Helper method to visually indicate the active filter button. */
    private void setFilterButtonActive(int activeStatus) {
        // Reset all buttons to default style
        btnFull.setStyle("-fx-opacity: 0.5;");
        btnAvg.setStyle("-fx-opacity: 0.5;");
        btnPending.setStyle("-fx-opacity: 0.5;");
        
        // Highlight the active button
        if (activeStatus == STATUS_FULL) {
            btnFull.setStyle("-fx-opacity: 1.0; -fx-border-color: #4CAF50; -fx-border-width: 3px;");
        } else if (activeStatus == STATUS_AVG) {
            btnAvg.setStyle("-fx-opacity: 1.0; -fx-border-color: #FFC107; -fx-border-width: 3px;");
        } else if (activeStatus == STATUS_PENDING) {
            btnPending.setStyle("-fx-opacity: 1.0; -fx-border-color: #E53935; -fx-border-width: 3px;");
        } else if (activeStatus == -1) {
            // When showing ALL items, slightly highlight all three
            btnFull.setStyle("-fx-opacity: 0.7;");
            btnAvg.setStyle("-fx-opacity: 0.7;");
            btnPending.setStyle("-fx-opacity: 0.7;");
        }
    }
    
    /** Creates a simple item row card without individual status buttons. */
    private HBox createItemRow(GroceryItem item) {
        Label nameLabel = new Label(item.getName());
        nameLabel.getStyleClass().add("item-name-label");
        
        // Display the current status color explicitly on the list item
        Label statusColor = new Label("●");
        if (item.getStatus() == STATUS_FULL) {
            statusColor.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 20px;");
        } else if (item.getStatus() == STATUS_AVG) {
            statusColor.setStyle("-fx-text-fill: #FFC107; -fx-font-size: 20px;");
        } else {
            statusColor.setStyle("-fx-text-fill: #E53935; -fx-font-size: 20px;");
        }
        
        Label statusText = new Label(item.getStatusText());
        statusText.setStyle("-fx-font-size: 10px; -fx-text-fill: #757575;");
        
        // --- New Requirement: Add a button to cycle status on the list item itself ---
        Button cycleStatusButton = new Button("Change Status");
        cycleStatusButton.getStyleClass().add("primary-button");
        cycleStatusButton.setStyle("-fx-background-color: #03A9F4; -fx-padding: 5px 10px;"); // Blue cycle button
        
        cycleStatusButton.setOnAction(e -> {
            int newStatus = (item.getStatus() + 1) % 3; // Cycles from 0 -> 1 -> 2 -> 0
            item.setStatus(newStatus);
            dbHelper.updateItemStatus(item.getId(), newStatus);
            
            // Re-load the list to update colors and potentially filter the item out
            loadItemsByStatus(-1); 
        });

        // HBox layout for the item card
        HBox itemRow = new HBox(15);
        itemRow.getStyleClass().add("item-card");
        itemRow.setAlignment(Pos.CENTER_LEFT);
        
        // Pane acts as a spacer to push the status buttons to the far right
        itemRow.getChildren().addAll(statusColor, nameLabel, new Pane(), cycleStatusButton);
        HBox.setHgrow(new Pane(), javafx.scene.layout.Priority.ALWAYS);
        
        return itemRow;
    }

    public Scene getScene() {
        return scene;
    }
}
