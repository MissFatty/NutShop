package com.example.comp333project.product;

import java.math.BigDecimal;

public class Product {
    private int productId;
    private int categoryId;
    private String categoryName;   // for display in table only
    private String productName;
    private BigDecimal price;
    private String description;
    private int currentStock;
    private boolean disabled;

    public Product() {}

    public Product(int categoryId, String productName, BigDecimal price,
                   String description, int currentStock, boolean disabled) {
        this.categoryId = categoryId;
        this.productName = productName;
        this.price = price;
        this.description = description;
        this.currentStock = currentStock;
        this.disabled = disabled;
    }

    public Product(int productId, int categoryId, String categoryName,
                   String productName, BigDecimal price,
                   String description, int currentStock, boolean disabled) {
        this.productId   = productId;
        this.categoryId  = categoryId;
        this.categoryName = categoryName;
        this.productName = productName;
        this.price       = price;
        this.description = description;
        this.currentStock = currentStock;
        this.disabled    = disabled;
    }

    public int getProductId()                  { return productId; }
    public void setProductId(int productId)    { this.productId = productId; }

    public int getCategoryId()                 { return categoryId; }
    public void setCategoryId(int categoryId)  { this.categoryId = categoryId; }

    public String getCategoryName()            { return categoryName; }
    public void setCategoryName(String n)      { this.categoryName = n; }

    public String getProductName()             { return productName; }
    public void setProductName(String n)       { this.productName = n; }

    public BigDecimal getPrice()               { return price; }
    public void setPrice(BigDecimal price)     { this.price = price; }

    public String getDescription()             { return description; }
    public void setDescription(String d)       { this.description = d; }

    public int getCurrentStock()               { return currentStock; }
    public void setCurrentStock(int s)         { this.currentStock = s; }

    public boolean isDisabled()                { return disabled; }
    public void setDisabled(boolean disabled)  { this.disabled = disabled; }

    @Override
    public String toString() { return productName; }
}
