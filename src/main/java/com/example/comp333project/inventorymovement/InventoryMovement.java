package com.example.comp333project.inventorymovement;

import java.time.LocalDate;

public class InventoryMovement {
    private int movementId;
    private int productId;
    private String productName;     // display only
    private int employeeId;
    private String employeeName;    // display only
    private Integer purchaseId;     // nullable
    private Integer orderId;        // nullable
    private int warehouseId;
    private String warehouseName;   // display only
    private int quantityChanged;
    private String movementType;    // Sale/Restock/Damage
    private LocalDate movementDate;

    public InventoryMovement() {}

    public InventoryMovement(int productId, int employeeId, Integer purchaseId,
                             Integer orderId, int warehouseId,
                             int quantityChanged, String movementType) {
        this.productId       = productId;
        this.employeeId       = employeeId;
        this.purchaseId       = purchaseId;
        this.orderId          = orderId;
        this.warehouseId      = warehouseId;
        this.quantityChanged  = quantityChanged;
        this.movementType     = movementType;
    }

    public InventoryMovement(int movementId, int productId, String productName,
                             int employeeId, String employeeName,
                             Integer purchaseId, Integer orderId,
                             int warehouseId, String warehouseName,
                             int quantityChanged, String movementType,
                             LocalDate movementDate) {
        this.movementId       = movementId;
        this.productId        = productId;
        this.productName      = productName;
        this.employeeId       = employeeId;
        this.employeeName     = employeeName;
        this.purchaseId       = purchaseId;
        this.orderId          = orderId;
        this.warehouseId      = warehouseId;
        this.warehouseName    = warehouseName;
        this.quantityChanged  = quantityChanged;
        this.movementType     = movementType;
        this.movementDate     = movementDate;
    }

    public int getMovementId()                     { return movementId; }
    public void setMovementId(int id)               { this.movementId = id; }

    public int getProductId()                       { return productId; }
    public void setProductId(int productId)         { this.productId = productId; }

    public String getProductName()                  { return productName; }
    public void setProductName(String n)            { this.productName = n; }

    public int getEmployeeId()                       { return employeeId; }
    public void setEmployeeId(int employeeId)        { this.employeeId = employeeId; }

    public String getEmployeeName()                  { return employeeName; }
    public void setEmployeeName(String n)            { this.employeeName = n; }

    public Integer getPurchaseId()                   { return purchaseId; }
    public void setPurchaseId(Integer purchaseId)    { this.purchaseId = purchaseId; }

    public Integer getOrderId()                      { return orderId; }
    public void setOrderId(Integer orderId)          { this.orderId = orderId; }

    public int getWarehouseId()                      { return warehouseId; }
    public void setWarehouseId(int warehouseId)      { this.warehouseId = warehouseId; }

    public String getWarehouseName()                 { return warehouseName; }
    public void setWarehouseName(String n)           { this.warehouseName = n; }

    public int getQuantityChanged()                  { return quantityChanged; }
    public void setQuantityChanged(int q)            { this.quantityChanged = q; }

    public String getMovementType()                  { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }

    public LocalDate getMovementDate()               { return movementDate; }
    public void setMovementDate(LocalDate d)         { this.movementDate = d; }

    @Override
    public String toString() { return "Movement #" + movementId; }
}
