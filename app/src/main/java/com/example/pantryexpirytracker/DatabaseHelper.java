package com.example.pantryexpirytracker;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    // the database file and its version
    private static final String DB_NAME = "Pantry_Expiry_Tracker.db";
    private static final int DB_VERSION = 2;
    private static DatabaseHelper instance;


    // table and column names for categories tables
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COL_CATEGORYID = "category_id";
    public static final String COL_CATEGORYNAME = "category_name";

    private static final String CREATE_CATEGORIES =
            "CREATE TABLE " + TABLE_CATEGORIES + " ("
                    + COL_CATEGORYID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CATEGORYNAME + " TEXT NOT NULL UNIQUE)";

    // table and column names for items table
    public static final String TABLE_ITEMS = "items";
    public static final String COL_ITEMID ="item_id";
    public static final String COL_FK_CATEGORYID ="category_id";
    public static final String COL_ITEMNAME ="item_name";
    public static final String COL_ITEMQTY ="item_quantity";
    public static final String COL_ITEMUNIT = "item_unit";
    public static final String COL_ITEMSTORAGE ="item_storage";
    public static final String COL_ITEMEXPIRY ="item_expiry_date";
    public static final String COL_ITEMSTATUS ="item_status";
    public static final String COL_ITEMADDEDAT ="item_added_at";

    private static final String CREATE_ITEM =
            "CREATE TABLE " + TABLE_ITEMS + " ("
                    + COL_ITEMID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_FK_CATEGORYID+ " INTEGER NOT NULL, "
                    + COL_ITEMNAME + " TEXT NOT NULL, "
                    + COL_ITEMQTY + " INTEGER NOT NULL DEFAULT 1 CHECK (" + COL_ITEMQTY + " >= 0), "
                    + COL_ITEMUNIT + " TEXT, " //e.g. pcs, pack, kg, bottle
                    + COL_ITEMSTORAGE + " TEXT NOT NULL DEFAULT 'Pantry'"
                    + " CHECK (" +COL_ITEMSTORAGE+ " IN ('Fridge','Freezer','Pantry')), "
                    + COL_ITEMEXPIRY + " TEXT NOT NULL, "
                    + COL_ITEMSTATUS + " TEXT NOT NULL DEFAULT 'IN_STOCK'"
                    + " CHECK (" + COL_ITEMSTATUS + " IN ('IN_STOCK','USED','DISCARDED')), "
                    + COL_ITEMADDEDAT + "  TEXT NOT NULL DEFAULT (datetime('now','localtime')), "
                    + " FOREIGN KEY ("+ COL_FK_CATEGORYID +") REFERENCES " + TABLE_CATEGORIES +"(" + COL_FK_CATEGORYID + ")"
                    + " ON DELETE RESTRICT)";

    //table and column name for shopping_list
    public static final String TABLE_SHOPPING_LIST ="shopping_list";
    public static final String COL_LISTID ="list_id";
    public static final String COL_FK_ITEMID ="item_id";
    public static final String COL_LISTITEMNAME ="item_name";// item_name
    public static final String COL_LISTQTY ="quantity";
    public static final String COL_LISTISBOUGHT ="is_bought";

    private static final String CREATE_SHOPPING_LIST =
            "CREATE TABLE " + TABLE_SHOPPING_LIST + "("
            + COL_LISTID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_FK_ITEMID + " INTEGER, "
            + COL_LISTITEMNAME + " TEXT NOT NULL, "
            + COL_LISTQTY + " INTEGER NOT NULL DEFAULT 1 CHECK (" + COL_LISTQTY + " >= 1), "
            + COL_LISTISBOUGHT + " INTEGER NOT NULL DEFAULT 0 CHECK (" + COL_LISTISBOUGHT + " IN (0,1)), "
        + "FOREIGN KEY (" + COL_FK_ITEMID + ") REFERENCES items(" + COL_ITEMID + ") ON DELETE SET NULL)";


    private static final String INSERT_DEFAULT_CATEGORIES =
            "INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CATEGORYNAME + ") VALUES "
                    + "('Dairy'), ('Produce'), ('Meat'), ('Bakery'), "
                    + "('Beverages'), ('Frozen'), ('Pantry/Canned'), ('Snacks');";

    private static final String INSERT_INITIAL_ITEMS =
            "INSERT INTO " + TABLE_ITEMS + " ("
                    + COL_FK_CATEGORYID + ", "
                    + COL_ITEMNAME + ", "
                    + COL_ITEMQTY + ", "
                    + COL_ITEMUNIT + ", "
                    + COL_ITEMSTORAGE + ", "
                    + COL_ITEMEXPIRY + ", "
                    + COL_ITEMSTATUS + ") VALUES "
                    + "((SELECT " + COL_CATEGORYID + " FROM " + TABLE_CATEGORIES + " WHERE " + COL_CATEGORYNAME + " = 'Pantry/Canned'), 'Flour', 1, 'pack', 'Pantry', '2026-12-02', 'IN_STOCK'), "
                    + "((SELECT " + COL_CATEGORYID + " FROM " + TABLE_CATEGORIES + " WHERE " + COL_CATEGORYNAME + " = 'Pantry/Canned'), 'Corn', 1, 'can', 'Pantry', '2027-01-04', 'IN_STOCK'), "
                    + "((SELECT " + COL_CATEGORYID + " FROM " + TABLE_CATEGORIES + " WHERE " + COL_CATEGORYNAME + " = 'Meat'), 'Meat', 1, 'kg', 'Freezer', '2026-06-23', 'IN_STOCK');";


    public DatabaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    //enforce FKs constraints
    @Override
    public void onConfigure(SQLiteDatabase db){
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CATEGORIES);
        db.execSQL(CREATE_ITEM);
        db.execSQL(CREATE_SHOPPING_LIST);

        db.execSQL(INSERT_DEFAULT_CATEGORIES);
        db.execSQL(INSERT_INITIAL_ITEMS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOPPING_LIST);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        onCreate(db);
    }
}
