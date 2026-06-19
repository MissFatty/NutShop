package com.example.comp333project.supplierproduct;

import java.math.BigDecimal;

public class SupplierProduct {
    private int supplierId;
    private String supplierName;  // display only
    private int productId;
    private String productName;   // display only
    private BigDecimal supplyPrice;

    public SupplierProduct() {}

    public SupplierProduct(int supplierId, int productId, BigDecimal supplyPrice) {
        this.supplierId  = supplierId;
        this.productId   = productId;
        this.supplyPrice = supplyPrice;
    }

    public SupplierProduct(int supplierId, String supplierName,
                           int productId, String productName,
                           BigDecimal supplyPrice) {
        this.supplierId   = supplierId;
        this.supplierName = supplierName;
        this.productId    = productId;
        this.productName  = productName;
        this.supplyPrice  = supplyPrice;
    }

    public int getSupplierId()                       { return supplierId; }
    public void setSupplierId(int supplierId)        { this.supplierId = supplierId; }

    public String getSupplierName()                  { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public int getProductId()                        { return productId; }
    public void setProductId(int productId)          { this.productId = productId; }

    public String getProductName()                   { return productName; }
    public void setProductName(String productName)   { this.productName = productName; }

    public BigDecimal getSupplyPrice()               { return supplyPrice; }
    public void setSupplyPrice(BigDecimal supplyPrice) { this.supplyPrice = supplyPrice; }
}
