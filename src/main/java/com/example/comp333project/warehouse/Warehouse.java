package com.example.comp333project.warehouse;

public class Warehouse {
    private int id;
    private String location;
    private int capacity;
    private boolean disabled;

    public Warehouse() {}

    public Warehouse(String location, int capacity) {
        this.location = location;
        this.capacity = capacity;
    }

    public Warehouse(int id, String location, int capacity, boolean disabled) {
        this.id = id;
        this.location = location;
        this.capacity = capacity;
        this.disabled = disabled;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }

    @Override
    public String toString() { return id + " - " + location; }
}