package com.example.comp333project.supplier;

public class Supplier {
    private int id;
    private String name;
    private String email;
    private String address;
    private boolean disabled;

    public Supplier() {
    }

    public Supplier(String name, String email, String address, boolean disabled) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.disabled = disabled;
    }

    public Supplier(int id, String name, String email, String address, boolean disabled) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.disabled = disabled;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }

    @Override
    public String toString() { return name; }
}