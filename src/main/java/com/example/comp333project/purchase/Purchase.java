package com.example.comp333project.purchase;

import java.time.LocalDate;

public class Purchase {
    private int purchaseId;
    private int supplierId;
    private String supplierName;   // display only
    private int employeeId;
    private String employeeName;   // display only
    private LocalDate purchaseDate;
    private boolean disabled;

    public Purchase() {}

    public Purchase(int supplierId, int employeeId) {
        this.supplierId = supplierId;
        this.employeeId = employeeId;
    }

    public Purchase(int purchaseId, int supplierId, String supplierName,
                    int employeeId, String employeeName,
                    LocalDate purchaseDate, boolean disabled) {
        this.purchaseId    = purchaseId;
        this.supplierId    = supplierId;
        this.supplierName  = supplierName;
        this.employeeId    = employeeId;
        this.employeeName  = employeeName;
        this.purchaseDate  = purchaseDate;
        this.disabled      = disabled;
    }

    public int getPurchaseId()                   { return purchaseId; }
    public void setPurchaseId(int purchaseId)     { this.purchaseId = purchaseId; }

    public int getSupplierId()                    { return supplierId; }
    public void setSupplierId(int supplierId)      { this.supplierId = supplierId; }

    public String getSupplierName()                { return supplierName; }
    public void setSupplierName(String n)          { this.supplierName = n; }

    public int getEmployeeId()                     { return employeeId; }
    public void setEmployeeId(int employeeId)      { this.employeeId = employeeId; }

    public String getEmployeeName()                { return employeeName; }
    public void setEmployeeName(String n)          { this.employeeName = n; }

    public LocalDate getPurchaseDate()             { return purchaseDate; }
    public void setPurchaseDate(LocalDate d)       { this.purchaseDate = d; }

    public boolean isDisabled()                    { return disabled; }
    public void setDisabled(boolean disabled)      { this.disabled = disabled; }

    @Override
    public String toString() { return "Purchase #" + purchaseId; }
}
