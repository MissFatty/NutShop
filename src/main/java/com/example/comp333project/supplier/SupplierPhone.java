package com.example.comp333project.supplier;

public class SupplierPhone {
    private int phoneId;
    private int supplierId;
    private String phoneNumber;

    public SupplierPhone() {}

    public SupplierPhone(int supplierId, String phoneNumber) {
        this.supplierId = supplierId;
        this.phoneNumber = phoneNumber;
    }

    public SupplierPhone(int phoneId, int supplierId, String phoneNumber) {
        this.phoneId = phoneId;
        this.supplierId = supplierId;
        this.phoneNumber = phoneNumber;
    }

    public int getPhoneId() { return phoneId; }
    public void setPhoneId(int phoneId) { this.phoneId = phoneId; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() { return phoneNumber; }
}