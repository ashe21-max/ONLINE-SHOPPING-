package com.papantsh.onlineshop.models;

public class PaymentMethod {
    private int id;
    private String name;
    private String description;
    private boolean isActive;
    private String iconUrl;
    
    // Constructor, getters, and setters
    public PaymentMethod() {}
    
    public PaymentMethod(int id, String name, String description, boolean isActive, String iconUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.iconUrl = iconUrl;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    
    @Override
    public String toString() {
        return name;
    }
}