package com.example.comp333project.purchaseitems;

import java.math.BigDecimal;

public class PurchaseItem {
    private int purchaseItemId;
    private int purchaseId;
    private int productId;
    private String productName;   // display only
    private int quantity;
    private BigDecimal costPerItem;

    public PurchaseItem() {}

    public PurchaseItem(int purchaseId, int productId, int quantity, BigDecimal costPerItem) {
        this.purchaseId  = purchaseId;
        this.productId   = productId;
        this.quantity    = quantity;
        this.costPerItem = costPerItem;
    }

    public PurchaseItem(int purchaseItemId, int purchaseId,
                        int productId, String productName,
                        int quantity, BigDecimal costPerItem) {
        this.purchaseItemId = purchaseItemId;
        this.purchaseId     = purchaseId;
        this.productId      = productId;
        this.productName    = productName;
        this.quantity        = quantity;
        this.costPerItem    = costPerItem;
    }

    public int getPurchaseItemId()                  { return purchaseItemId; }
    public void setPurchaseItemId(int id)           { this.purchaseItemId = id; }

    public int getPurchaseId()                      { return purchaseId; }
    public void setPurchaseId(int purchaseId)       { this.purchaseId = purchaseId; }

    public int getProductId()                       { return productId; }
    public void setProductId(int productId)         { this.productId = productId; }

    public String getProductName()                  { return productName; }
    public void setProductName(String n)            { this.productName = n; }

    public int getQuantity()                        { return quantity; }
    public void setQuantity(int quantity)           { this.quantity = quantity; }

    public BigDecimal getCostPerItem()              { return costPerItem; }
    public void setCostPerItem(BigDecimal cost)     { this.costPerItem = cost; }

    // total cost for this line item
    public BigDecimal getTotalCost() {
        if (costPerItem == null) return BigDecimal.ZERO;
        return costPerItem.multiply(BigDecimal.valueOf(quantity));
    }
}