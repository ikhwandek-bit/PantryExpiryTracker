package com.example.pantryexpirytracker.model;

public class Item {
    public final long id;          // 0 means "not saved yet"
    public final long categoryId;
    public final String name;
    public final int quantity;
    public final String unit;
    public final String storage;
    public final String expiryDate; // yyyy-MM-dd
    public final String status;

    // use this when building a row that does not exist in the database yet
    public Item(long categoryId, String name, int quantity, String unit,
                String storage, String expiryDate, String status) {
        this(0, categoryId, name, quantity, unit, storage, expiryDate, status);
    }

    // use this when reading an existing row
    public Item(long id, long categoryId, String name, int quantity, String unit,
                String storage, String expiryDate, String status) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.storage = storage;
        this.expiryDate = expiryDate;
        this.status = status;
    }
}
