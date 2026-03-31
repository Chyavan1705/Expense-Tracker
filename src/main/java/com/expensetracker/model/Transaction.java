package com.expensetracker.model;

import java.time.LocalDate;

public class Transaction {

    private int id;
    private double amount;
    private int categoryId;
    private String categoryName;
    private String type; // "income" or "expense"
    private LocalDate date;
    private String description;

    public Transaction() {}

    public Transaction(double amount, int categoryId, String type, LocalDate date, String description) {
        this.amount = amount;
        this.categoryId = categoryId;
        this.type = type;
        this.date = date;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
