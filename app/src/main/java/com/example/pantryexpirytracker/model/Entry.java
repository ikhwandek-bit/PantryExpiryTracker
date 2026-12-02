package com.example.pantryexpirytracker.model;

public class Entry {
    public final long id;
    public final Long itemId;   // null when the entry is not linked to an item
    public final String name;
    public final int quantity;
    public final boolean bought;

    public Entry(long id, Long itemId, String name, int quantity, boolean bought) {
        this.id = id;
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
        this.bought = bought;
    }
}
