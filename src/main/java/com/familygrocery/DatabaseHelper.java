package com.familygrocery;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.familygrocery.models.FamilyMember;
import com.familygrocery.models.GroceryItem;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:groceryapp.db";
    
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initializeDatabase() {
        // Step 1: Create Tables
        String sqlCreateTables = "CREATE TABLE IF NOT EXISTS families (id INTEGER PRIMARY KEY, access_code TEXT UNIQUE);" +
                                 "CREATE TABLE IF NOT EXISTS members (id INTEGER PRIMARY KEY, email TEXT UNIQUE, password_hash TEXT, family_id INTEGER, name TEXT);" +
                                 "CREATE TABLE IF NOT EXISTS items (id INTEGER PRIMARY KEY, family_id INTEGER, name TEXT, status INTEGER);";
        
        // Step 2: Insert Default Family and User
        String sqlInsertDefaults = "INSERT OR IGNORE INTO families (id, access_code) VALUES (1, 'FAMILYCODE');" +
                                   "INSERT OR IGNORE INTO members (id, email, password_hash, family_id, name) VALUES (1, 'user@family.com', 'password', 1, 'Admin');";

        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement()) {
            
            // Execute table creation commands
            for (String command : sqlCreateTables.split(";")) {
                if (!command.trim().isEmpty()) {
                    stmt.execute(command);
                }
            }
            
            // Execute default data insertion commands
            for (String command : sqlInsertDefaults.split(";")) {
                 if (!command.trim().isEmpty()) {
                    stmt.execute(command);
                }
            }
        } catch (SQLException e) {
            System.err.println("DB Initialization Error: " + e.getMessage());
        }
    }

    // --- Authentication Method for Existing Users ---
    public FamilyMember authenticateUser(String email, String password) {
        // NOTE: password_hash field stores the plaintext 'password' for the default user in this example.
        String sql = "SELECT id, family_id, name FROM members WHERE email = ? AND password_hash = ?";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.setString(2, password); 
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new FamilyMember(
                    rs.getInt("id"), 
                    email, 
                    password, 
                    rs.getInt("family_id"), 
                    rs.getString("name")
                );
            }
        } catch (SQLException e) {
            System.err.println("Authentication Error: " + e.getMessage());
        }
        return null;
    }


    // --- Core Login Flow Method: Authenticate or Join Family ---
    public FamilyMember authenticateOrJoin(String email, String credential) {
        // 1. Try to authenticate as a standard user with email/password
        FamilyMember member = authenticateUser(email, credential);
        if (member != null) {
            System.out.println("DEBUG: User authenticated successfully.");
            return member;
        }

        // 2. If authentication failed, try to join a family using the credential as an Access Code
        try (Connection conn = getConnection()) {
            String sqlCheckFamily = "SELECT id FROM families WHERE access_code = ?";
            PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheckFamily);
            pstmtCheck.setString(1, credential);
            ResultSet rs = pstmtCheck.executeQuery();

            if (rs.next()) {
                int familyId = rs.getInt("id");
                
                // Check if the email already exists in the system (cannot join if email is already in use)
                String sqlCheckEmail = "SELECT id FROM members WHERE email = ?";
                PreparedStatement pstmtCheckEmail = conn.prepareStatement(sqlCheckEmail);
                pstmtCheckEmail.setString(1, email);
                if(pstmtCheckEmail.executeQuery().next()){
                    System.out.println("DEBUG: Email already registered.");
                    return null; // Email already registered, join failed.
                }
                
                // Register a new member to this family ID.
                String sqlRegister = "INSERT INTO members (email, password_hash, family_id, name) VALUES (?, ?, ?, ?)";
                PreparedStatement pstmtRegister = conn.prepareStatement(sqlRegister, Statement.RETURN_GENERATED_KEYS);
                
                // Set a placeholder password and name for the new member joining via code
                pstmtRegister.setString(1, email);
                pstmtRegister.setString(2, "shared_access");
                pstmtRegister.setInt(3, familyId);
                pstmtRegister.setString(4, "Member_" + (System.currentTimeMillis() % 1000));
                
                pstmtRegister.executeUpdate();
                
                try (ResultSet generatedKeys = pstmtRegister.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int newMemberId = generatedKeys.getInt(1);
                        System.out.println("DEBUG: New member joined family " + familyId + " with email " + email);
                        return new FamilyMember(newMemberId, email, "shared_access", familyId, "Member_" + newMemberId);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during Authentication/Join: " + e.getMessage());
        }
        
        return null; // Both login and join failed
    }
    
    public List<GroceryItem> getAllItemsForFamily(int familyId) { 
        List<GroceryItem> items = new ArrayList<>();
        String sql = "SELECT id, name, status FROM items WHERE family_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, familyId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(new GroceryItem(
                    rs.getInt("id"), 
                    familyId, 
                    rs.getString("name"), 
                    rs.getInt("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching items: " + e.getMessage());
        }
        return items;
    }

    public void insertNewItem(GroceryItem item) { 
        String sql = "INSERT INTO items (family_id, name, status) VALUES (?, ?, ?)";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, item.getFamilyId());
            pstmt.setString(2, item.getName());
            pstmt.setInt(3, item.getStatus());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error inserting new item: " + e.getMessage());
        }
    }
    
    public void updateItemStatus(int itemId, int newStatus) { 
        String sql = "UPDATE items SET status = ? WHERE id = ?";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newStatus);
            pstmt.setInt(2, itemId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating status: " + e.getMessage());
        }
    }

    public void insertPredefinedItems(int familyId) {
        List<String> defaultItems = List.of(
            "Milk", "Eggs", "Bread", "Apples", "Bananas", "Lettuce", "Tomatoes", "Chicken Breast", 
            "Ground Beef", "Pasta", "Canned Tomatoes", "Coffee", "Sugar", "Salt", "Olive Oil", 
            "Flour", "Cereal", "Cheese", "Butter", "Yogurt", "Oranges", "Potatoes", "Onions", 
            "Garlic", "Carrots", "Spinach", "Frozen Peas", "Frozen Pizza", "Ice Cream", "Bacon",
            "Sausage", "Tuna (Canned)", "Rice", "Oatmeal", "Pancake Mix", "Maple Syrup", "Jelly",
            "Peanut Butter", "Ketchup", "Mustard", "Mayonnaise", "Soy Sauce", "Hot Sauce", 
            "Dish Soap", "Laundry Detergent", "Toilet Paper", "Paper Towels", "Shampoo", "Soap",
            "Grapes", "Pears", "Cucumbers", "Celery", "Broccoli", "Fish Fillets", "Shrimp", 
            "Almond Milk", "Tea Bags", "Honey", "Jam", "Canned Beans", "Canned Corn", "Black Pepper", 
            "Cinnamon", "Vanilla Extract", "Baking Soda", "Baking Powder", "Tortillas", "Tortilla Chips",
            "Salsa", "Sour Cream", "Juice", "Water Bottles", "Soda", "Wine", "Beer", "Frozen Berries", 
            "Frozen Chicken Tenders", "Snack Bars", "Crackers", "Nuts", "Dog Food", "Cat Food", 
            "Cleaning Spray", "Sponges", "Aluminum Foil", "Plastic Wrap", "Sandwich Bags", "Trash Bags",
            "Hand Soap", "Body Wash", "Toothpaste", "Mouthwash", "Hair Conditioner", "Razor Blades",
            "Band-Aids", "Tylenol", "Vitamins", "Cooking Oil"
        );
        
        String sql = "INSERT OR IGNORE INTO items (family_id, name, status) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (String item : defaultItems) {
                pstmt.setInt(1, familyId);
                pstmt.setString(2, item);
                pstmt.setInt(3, 2); // Default status: GREEN (Full)
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
             System.err.println("Error inserting predefined items: " + e.getMessage());
        }
    }
}



