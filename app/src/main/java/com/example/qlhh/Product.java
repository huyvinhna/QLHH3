package com.example.qlhh;

public class Product {
    private int id;
    private String code;
    private String name;
    private long categoryId;
    private double initialQuantity;
    private double currentQuantity;
    private String description;

    public Product() {
    }

    public Product(int id, String code, String name, long categoryId, double initialQuantity, double currentQuantity, String description) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.categoryId = categoryId;
        this.initialQuantity = initialQuantity;
        this.currentQuantity = currentQuantity;
        this.description = description;
    }

    // Getter & Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public double getInitialQuantity() {
        return initialQuantity;
    }

    public void setInitialQuantity(double initialQuantity) {
        this.initialQuantity = initialQuantity;
    }

    public double getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(double currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
