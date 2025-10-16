package com.familygrocery.models;

public class GroceryItem {
    private int id;
    private int familyId;
    private String name;
    // Status: 0=RED (Low/Out), 1=YELLOW (Average/Little), 2=GREEN (Full)
    private int status; 

    public GroceryItem(int id, int familyId, String name, int status) {
        this.id = id;
        this.familyId = familyId;
        this.name = name;
        this.status = status;
    }
    
    // Getters
    public int getId() { return id; }
    public int getFamilyId() { return familyId; }
    public String getName() { return name; }
    public int getStatus() { return status; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setStatus(int status) { this.status = status; }
    
    // Helper to get status text for UI
    public String getStatusText() {
        return switch (status) {
            case 0 -> "OUT OF STOCK";
            case 1 -> "AVERAGE STOCK";
            case 2 -> "FULL STOCK";
            default -> "UNKNOWN";
        };
    }
}
