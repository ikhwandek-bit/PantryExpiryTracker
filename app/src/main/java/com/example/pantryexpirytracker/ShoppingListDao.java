package com.example.pantryexpirytracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class ShoppingListDao {

    private final DatabaseHelper dbHelper;

    public static class Entry {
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

    public ShoppingListDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // everything on the list, unbought first, then alphabetically
    public List<Entry> getAll() {
        List<Entry> entries = new ArrayList<>();
        String orderBy = DatabaseHelper.COL_LISTISBOUGHT + " ASC, "
                + DatabaseHelper.COL_LISTITEMNAME + " ASC";

        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_SHOPPING_LIST, null, null, null, null, null, orderBy)) {

            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LISTID);
            int itemIdIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FK_ITEMID);
            int nameIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LISTITEMNAME);
            int qtyIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LISTQTY);
            int boughtIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LISTISBOUGHT);

            while (cursor.moveToNext()) {
                entries.add(new Entry(
                        cursor.getLong(idIndex),
                        cursor.isNull(itemIdIndex) ? null : cursor.getLong(itemIdIndex),
                        cursor.getString(nameIndex),
                        cursor.getInt(qtyIndex),
                        cursor.getInt(boughtIndex) == 1));
            }
        }
        return entries;
    }

    // returns the new list row id, or -1 if itemId does not exist in the items table
    public long add(String name, int quantity, Long itemId) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_LISTITEMNAME, name);
        values.put(DatabaseHelper.COL_LISTQTY, quantity);

        // the column is nullable, so a free-text entry stores null here
        if (itemId == null) {
            values.putNull(DatabaseHelper.COL_FK_ITEMID);
        } else {
            values.put(DatabaseHelper.COL_FK_ITEMID, itemId);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert(DatabaseHelper.TABLE_SHOPPING_LIST, null, values);
    }

    // ticks or unticks a row; false if the id does not exist
    public boolean setBought(long listId, boolean bought) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_LISTISBOUGHT, bought ? 1 : 0);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.update(
                DatabaseHelper.TABLE_SHOPPING_LIST,
                values,
                DatabaseHelper.COL_LISTID + " = ?",
                new String[]{ String.valueOf(listId) });

        return rows > 0;
    }

    // false if the id does not exist
    public boolean delete(long listId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                DatabaseHelper.TABLE_SHOPPING_LIST,
                DatabaseHelper.COL_LISTID + " = ?",
                new String[]{ String.valueOf(listId) });
        return rows > 0;
    }

    // removes every ticked row, returns how many were removed
    public int clearBought() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_SHOPPING_LIST,
                DatabaseHelper.COL_LISTISBOUGHT + " = 1",
                null);
    }
}
