package com.example.myapplication.models;

import java.util.Date;

public class ExpenseData {
    private String id;
    private double amount;
    private String currency;
    private String category;
    private String remark;
    private String createdBy;
    private Date createdDate;

    // Constructors
    public ExpenseData() {
        this.currency = "USD";
        this.createdDate = new Date();
    }

    // Getters and Setters - MAKE SURE THESE EXACT NAMES
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}