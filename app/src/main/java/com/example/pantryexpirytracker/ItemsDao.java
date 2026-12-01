package com.example.pantryexpirytracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ItemsDao {

    // item_status values allowed by the CHECK constraint in DatabaseHelper
    public static final String STATUS_IN_STOCK = "IN_STOCK";
    public static final String STATUS_USED = "USED";
    public static final String STATUS_DISCARDED = "DISCARDED";

    // item_expiry_date is TEXT, so every comparison depends on this one format.
    // The UI must build expiry strings with toStorageDate(), never by hand.
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    private final DatabaseHelper dbHelper;

    public static class Item {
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

    public ItemsDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // every item still in stock, soonest expiry first
    public List<Item> getInStockSorted() {
        return queryItems(
                DatabaseHelper.COL_ITEMSTATUS + " = ?",
                new String[]{ STATUS_IN_STOCK },
                DatabaseHelper.COL_ITEMEXPIRY + " ASC");
    }

    // in-stock items expiring within the next `days` days, soonest first.
    // already-expired items are included on purpose: they are the most urgent.
    public List<Item> getExpiringSoon(int days) {
        String cutoff = toStorageDate(addDays(System.currentTimeMillis(), days));

        return queryItems(
                DatabaseHelper.COL_ITEMEXPIRY + " <= ? AND " + DatabaseHelper.COL_ITEMSTATUS + " = ?",
                new String[]{ cutoff, STATUS_IN_STOCK },
                DatabaseHelper.COL_ITEMEXPIRY + " ASC");
    }

    // null if the id does not exist
    public Item getById(long itemId) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_ITEMS, null,
                DatabaseHelper.COL_ITEMID + " = ?", new String[]{ String.valueOf(itemId) },
                null, null, null)) {

            return cursor.moveToFirst() ? readItem(cursor) : null;
        }
    }

    // returns the new item id, or -1 if the row was rejected
    // (duplicate/invalid category_id, quantity below 0, unknown storage or status)
    public long insert(Item item) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_FK_CATEGORYID, item.categoryId);
        values.put(DatabaseHelper.COL_ITEMNAME, item.name);
        values.put(DatabaseHelper.COL_ITEMQTY, item.quantity);
        values.put(DatabaseHelper.COL_ITEMUNIT, item.unit);
        values.put(DatabaseHelper.COL_ITEMSTORAGE, item.storage);
        values.put(DatabaseHelper.COL_ITEMEXPIRY, item.expiryDate);
        values.put(DatabaseHelper.COL_ITEMSTATUS, item.status);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // insert() swallows the constraint error and returns -1
        return db.insert(DatabaseHelper.TABLE_ITEMS, null, values);
    }

    // partial update: only the columns present in `values` are written.
    // returns rows updated (0 = no such item), or -1 if a constraint rejected the change.
    public int update(long itemId, ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            return db.update(
                    DatabaseHelper.TABLE_ITEMS,
                    values,
                    DatabaseHelper.COL_ITEMID + " = ?",
                    new String[]{ String.valueOf(itemId) });
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    // full-row update, for an edit form that holds a complete Item
    public int update(Item item) {
        if (item.id <= 0) {
            throw new IllegalArgumentException("cannot update an item with no id");
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_FK_CATEGORYID, item.categoryId);
        values.put(DatabaseHelper.COL_ITEMNAME, item.name);
        values.put(DatabaseHelper.COL_ITEMQTY, item.quantity);
        values.put(DatabaseHelper.COL_ITEMUNIT, item.unit);
        values.put(DatabaseHelper.COL_ITEMSTORAGE, item.storage);
        values.put(DatabaseHelper.COL_ITEMEXPIRY, item.expiryDate);
        values.put(DatabaseHelper.COL_ITEMSTATUS, item.status);

        return update(item.id, values);
    }

    // shopping_list rows that point at this item get item_id = NULL (ON DELETE SET NULL),
    // they are not deleted with it
    public boolean delete(long itemId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                DatabaseHelper.TABLE_ITEMS,
                DatabaseHelper.COL_ITEMID + " = ?",
                new String[]{ String.valueOf(itemId) });
        return rows > 0;
    }

    // moves an item to IN_STOCK / USED / DISCARDED
    public boolean setStatus(long itemId, String status) {
        if (!isValidStatus(status)) {
            throw new IllegalArgumentException("unknown item status: " + status);
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEMSTATUS, status);
        return update(itemId, values) > 0;
    }

    public static boolean isValidStatus(String status) {
        return STATUS_IN_STOCK.equals(status)
                || STATUS_USED.equals(status)
                || STATUS_DISCARDED.equals(status);
    }

    // converts a timestamp to the yyyy-MM-dd string the items table expects
    public static String toStorageDate(long epochMillis) {
        return new SimpleDateFormat(DATE_PATTERN, Locale.US).format(new Date(epochMillis));
    }

    private static long addDays(long epochMillis, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(epochMillis);
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTimeInMillis();
    }

    private List<Item> queryItems(String selection, String[] selectionArgs, String orderBy) {
        List<Item> items = new ArrayList<>();

        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_ITEMS, null, selection, selectionArgs, null, null, orderBy)) {

            while (cursor.moveToNext()) {
                items.add(readItem(cursor));
            }
        }
        return items;
    }

    private Item readItem(Cursor cursor) {
        return new Item(
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FK_CATEGORYID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMNAME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMQTY)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMUNIT)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMSTORAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMEXPIRY)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEMSTATUS)));
    }
}
