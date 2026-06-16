package com.example.comp333project.review;

import java.time.LocalDate;

public class Review {
    private int reviewId;
    private int customerId;
    private String customerName;  // display only
    private int productId;
    private String productName;   // display only
    private int rating;
    private String comment;
    private LocalDate reviewDate;

    public Review() {}

    public Review(int customerId, int productId, int rating, String comment) {
        this.customerId = customerId;
        this.productId  = productId;
        this.rating     = rating;
        this.comment    = comment;
    }

    public Review(int reviewId, int customerId, String customerName,
                  int productId, String productName,
                  int rating, String comment, LocalDate reviewDate) {
        this.reviewId     = reviewId;
        this.customerId   = customerId;
        this.customerName = customerName;
        this.productId    = productId;
        this.productName  = productName;
        this.rating       = rating;
        this.comment      = comment;
        this.reviewDate   = reviewDate;
    }

    public int getReviewId()                     { return reviewId; }
    public void setReviewId(int reviewId)        { this.reviewId = reviewId; }

    public int getCustomerId()                   { return customerId; }
    public void setCustomerId(int customerId)    { this.customerId = customerId; }

    public String getCustomerName()              { return customerName; }
    public void setCustomerName(String n)        { this.customerName = n; }

    public int getProductId()                    { return productId; }
    public void setProductId(int productId)      { this.productId = productId; }

    public String getProductName()               { return productName; }
    public void setProductName(String n)         { this.productName = n; }

    public int getRating()                       { return rating; }
    public void setRating(int rating)            { this.rating = rating; }

    public String getComment()                   { return comment; }
    public void setComment(String comment)       { this.comment = comment; }

    public LocalDate getReviewDate()             { return reviewDate; }
    public void setReviewDate(LocalDate d)       { this.reviewDate = d; }

    @Override
    public String toString() { return "Review #" + reviewId; }
}
