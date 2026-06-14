package com.example.comp333project.category;

public class Category {
    private int id;
    private String name;
    private String description;
    private boolean disabled;

    public Category() {}

    public Category(String name, String description, boolean disabled) {
        this.name = name;
        this.description = description;
        this.disabled = disabled;
    }

    public Category(int id, String name, String description, boolean disabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.disabled = disabled;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }

    @Override
    public String toString() { return name; }
}
