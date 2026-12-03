package com.example.pantryexpirytracker.Dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.example.pantryexpirytracker.DatabaseHelper;
import com.example.pantryexpirytracker.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoriesDao {

    private final DatabaseHelper dbHelper;

    public CategoriesDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }
    public List<Category> getAll() {
        List<Category> categories = new ArrayList<>();
        String orderBy = DatabaseHelper.COL_CATEGORYNAME + " ASC";

        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_CATEGORIES, null, null, null, null, null, orderBy)) {

            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORYID);
            int nameIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORYNAME);

            while (cursor.moveToNext()) {
                categories.add(new Category(cursor.getLong(idIndex), cursor.getString(nameIndex)));
            }
        }

        if (categories.isEmpty()) {
            String[] defaultCategories = {
                    "Dairy", "Produce", "Meat", "Bakery",
                    "Beverages", "Frozen", "Pantry/Canned", "Snacks"
            };
            for (String cat : defaultCategories) {
                insert(cat);
            }
            return getAll();
        }

        return categories;
    }

    public long insert(String categoryName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CATEGORYNAME, categoryName);
        return db.insert(DatabaseHelper.TABLE_CATEGORIES, null, values);
    }

    // returns true if the id exists and the row was written
    public int update(long categoryId, String newName) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CATEGORYNAME, newName);

        try {
            return dbHelper.getWritableDatabase().update(
                    DatabaseHelper.TABLE_CATEGORIES,
                    values,
                    DatabaseHelper.COL_CATEGORYID + " = ?",
                    new String[]{ String.valueOf(categoryId) });
        } catch (SQLiteConstraintException e) {
            return -1;
        }
    }

    // returns false if the id does not exist or the category still has items
    public boolean delete(long categoryId) {
        try {
            int rows = dbHelper.getWritableDatabase().delete(
                    DatabaseHelper.TABLE_CATEGORIES,
                    DatabaseHelper.COL_CATEGORYID + " = ?",
                    new String[]{ String.valueOf(categoryId) });
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;   // items still reference this category (ON DELETE RESTRICT)
        }
    }
}
