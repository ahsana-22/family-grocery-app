package com.familygrocery.models;

public class FamilyMember {
    private int id;
    private String email;
    private String passwordHash; 
    private int familyId; 
    private String name;

    public FamilyMember(int id, String email, String passwordHash, int familyId, String name) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.familyId = familyId;
        this.name = name;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public int getFamilyId() { return familyId; }
    public String getEmail() { return email; }
    
    // CRITICAL FIX: The method the compiler was looking for
    public String getName() { return name; } 
}
