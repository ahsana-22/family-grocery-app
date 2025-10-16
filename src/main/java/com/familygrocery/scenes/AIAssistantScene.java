package com.familygrocery.scenes;

import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AIAssistantScene {
    private Scene scene;
    private TextArea chatHistory = new TextArea();
    private TextField dishInput = new TextField();
    private Button sendButton = new Button("Send");

    public AIAssistantScene(Stage primaryStage, GroceryListScene callerScene) {
        
        // Apply Style Classes
        chatHistory.getStyleClass().add("text-field");
        chatHistory.setStyle("-fx-control-inner-background: #fff; -fx-opacity: 1.0;");
        dishInput.getStyleClass().add("text-field");
        sendButton.getStyleClass().add("primary-button");
        sendButton.setStyle("-fx-background-color: #42A5F5;"); // Blue for chat action

        chatHistory.setEditable(false);
        chatHistory.setWrapText(true);
        VBox.setVgrow(chatHistory, javafx.scene.layout.Priority.ALWAYS);
        
        chatHistory.appendText("AI Assistant: Hello! Tell me the name of a dish (e.g., Pancakes), and I'll list the ingredients you need.\n\n");
        
        sendButton.setOnAction(e -> {
            String dishName = dishInput.getText().trim();
            if (dishName.isEmpty()) return;
            
            chatHistory.appendText("You: " + dishName + "\n");
            
            // The RecipeBook method handles the lookup and returns the result string
            String ingredients = RecipeBook.getIngredients(dishName); 
            
            chatHistory.appendText("AI: " + ingredients + "\n\n");
            dishInput.clear();
        });

        Button backButton = new Button("Back to List");
        backButton.setStyle("-fx-background-color: #757575; -fx-text-fill: white; -fx-background-radius: 8px; -fx-padding: 8px 15px;");

        backButton.setOnAction(e -> primaryStage.setScene(callerScene.getScene()));

        VBox layout = new VBox(10, chatHistory, dishInput, sendButton, backButton);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.BOTTOM_CENTER);
        layout.getStyleClass().add("scene-background");
        
        this.scene = new Scene(layout, 400, 600);
    }

    public Scene getScene() {
        return scene;
    }
    
    // --- RecipeBook: Hardcoded AI Logic (23 Recipes) ---
    private static class RecipeBook {
        private static final Map<String, String> RECIPES = new HashMap<>();
        
        static {
            // 23 Hardcoded Recipes (keys are always lowercase)
            RECIPES.put("pancakes", "Flour, Eggs, Milk, Sugar, Baking Powder, Butter, Maple Syrup (Optional)");
            RECIPES.put("spaghetti bolognese", "Ground Beef, Spaghetti, Canned Tomatoes, Onion, Garlic, Olive Oil, Parmesan Cheese, Basil");
            RECIPES.put("tacos", "Tortillas, Ground Beef, Taco Seasoning, Lettuce, Salsa, Sour Cream, Shredded Cheese");
            RECIPES.put("scrambled eggs", "Eggs, Milk or Cream, Butter, Salt, Pepper");
            RECIPES.put("grilled cheese", "Bread, Cheddar Cheese, Butter");
            RECIPES.put("smoothie", "Banana, Berries, Yogurt, Milk/Almond Milk");
            RECIPES.put("tomato soup", "Canned Tomatoes, Vegetable Broth, Onion, Garlic, Cream/Milk");
            RECIPES.put("chili", "Ground Beef, Kidney Beans, Canned Tomatoes, Onion, Chili Powder, Cumin");
            RECIPES.put("mac and cheese", "Macaroni Pasta, Butter, Flour, Milk, Cheddar Cheese");
            RECIPES.put("chicken stir fry", "Chicken Breast, Broccoli, Carrots, Soy Sauce, Rice, Sesame Oil");
            RECIPES.put("chocolate chip cookies", "Flour, Butter, Sugar (Brown and White), Eggs, Vanilla Extract, Baking Soda, Chocolate Chips");
            RECIPES.put("omelette", "Eggs, Milk/Water, Cheese, Ham/Veggies, Butter");
            RECIPES.put("tuna sandwich", "Canned Tuna, Mayonnaise, Celery, Bread, Lettuce");
            RECIPES.put("guacamole", "Avocado, Lime, Onion, Cilantro, Salt");
            RECIPES.put("pizza", "Pizza Dough, Tomato Sauce, Mozzarella Cheese, Pepperoni/Toppings");
            RECIPES.put("caeser salad", "Romaine Lettuce, Croutons, Parmesan Cheese, Caesar Dressing");
            RECIPES.put("meatloaf", "Ground Beef, Bread Crumbs, Eggs, Onion, Ketchup, Mustard, Salt, Pepper");
            RECIPES.put("baked potatoes", "Potatoes, Butter, Sour Cream, Salt, Pepper, Chives");
            RECIPES.put("french toast", "Bread, Eggs, Milk, Cinnamon, Vanilla Extract, Syrup");
            RECIPES.put("lasagna", "Lasagna Noodles, Ground Meat, Tomato Sauce, Ricotta Cheese, Mozzarella, Parmesan");
            RECIPES.put("hummus", "Chickpeas (Canned), Tahini, Lemon Juice, Garlic, Olive Oil");
            RECIPES.put("lemonade", "Lemons, Sugar, Water");
            RECIPES.put("brownies", "Flour, Cocoa Powder, Butter, Eggs, Sugar, Vanilla Extract");
        }
        
        public static String getIngredients(String dishName) {
            // CRITICAL FIX: Ensure input is lowercase and trimmed for lookup.
            String key = dishName.toLowerCase().trim();
            if (RECIPES.containsKey(key)) {
                return "The ingredients for " + dishName + " are: " + RECIPES.get(key) + ".";
            }
            return "Sorry, I can't find ingredients for '" + dishName + "'. Try one of my hardcoded recipes like 'Pancakes' or 'Tacos'.";
        }
    }
}
