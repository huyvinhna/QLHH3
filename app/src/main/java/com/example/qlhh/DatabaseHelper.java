package com.example.qlhh.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

import com.example.qlhh.Product;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "qlhh.db";
    private static final int DB_VERSION = 1;

    // ==== CATEGORY TABLE ====
    public static final String TABLE_CATEGORY = "category";
    public static final String COL_CAT_ID = "id";
    public static final String COL_CAT_CODE = "code";
    public static final String COL_CAT_NAME = "name";
    public static final String COL_CAT_DESC = "description";

    // ==== PRODUCT TABLE ====
    public static final String TABLE_PRODUCT = "product";
    public static final String COL_PROD_ID = "id";
    public static final String COL_PROD_CODE = "code";
    public static final String COL_PROD_NAME = "name";
    public static final String COL_PROD_CAT_ID = "category_id";
    public static final String COL_PROD_INIT_Q = "initial_quantity";
    public static final String COL_PROD_CUR_Q = "current_quantity";
    public static final String COL_PROD_DESC = "description";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCategory = "CREATE TABLE " + TABLE_CATEGORY + " (" +
                COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_CODE + " TEXT NOT NULL UNIQUE, " +
                COL_CAT_NAME + " TEXT NOT NULL, " +
                COL_CAT_DESC + " TEXT);";

        String createProduct = "CREATE TABLE " + TABLE_PRODUCT + " (" +
                COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PROD_CODE + " TEXT NOT NULL UNIQUE, " +
                COL_PROD_NAME + " TEXT NOT NULL, " +
                COL_PROD_CAT_ID + " INTEGER NOT NULL, " +
                COL_PROD_INIT_Q + " REAL NOT NULL, " +
                COL_PROD_CUR_Q + " REAL NOT NULL, " +
                COL_PROD_DESC + " TEXT, " +
                "FOREIGN KEY(" + COL_PROD_CAT_ID + ") REFERENCES " + TABLE_CATEGORY + "(" + COL_CAT_ID + ") ON DELETE CASCADE);";

        db.execSQL(createCategory);
        db.execSQL(createProduct);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
        onCreate(db);
    }

    // ==== CATEGORY CRUD ====

    public long insertCategory(String code, String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_CODE, code);
        cv.put(COL_CAT_NAME, name);
        cv.put(COL_CAT_DESC, description);
        return db.insert(TABLE_CATEGORY, null, cv);
    }

    public Cursor getAllCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CATEGORY + " ORDER BY " + COL_CAT_NAME, null);
    }

    public Cursor getCategoryById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CATEGORY + " WHERE " + COL_CAT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int updateCategory(long id, String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_NAME, name);
        cv.put(COL_CAT_DESC, description);
        return db.update(TABLE_CATEGORY, cv, COL_CAT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteCategory(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CATEGORY, COL_CAT_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ==== PRODUCT CRUD ====

    public long insertProduct(String code, String name, long categoryId,
                              double initialQty, double currentQty, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PROD_CODE, code);
        cv.put(COL_PROD_NAME, name);
        cv.put(COL_PROD_CAT_ID, categoryId);
        cv.put(COL_PROD_INIT_Q, initialQty);
        cv.put(COL_PROD_CUR_Q, currentQty);
        cv.put(COL_PROD_DESC, description);
        return db.insert(TABLE_PRODUCT, null, cv);
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_PRODUCT, null);

        if (c.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(c.getInt(c.getColumnIndexOrThrow(COL_PROD_ID)));
                p.setCode(c.getString(c.getColumnIndexOrThrow(COL_PROD_CODE)));
                p.setName(c.getString(c.getColumnIndexOrThrow(COL_PROD_NAME)));
                p.setCategoryId(c.getInt(c.getColumnIndexOrThrow(COL_PROD_CAT_ID)));
                p.setInitialQuantity(c.getDouble(c.getColumnIndexOrThrow(COL_PROD_INIT_Q)));
                p.setCurrentQuantity(c.getDouble(c.getColumnIndexOrThrow(COL_PROD_CUR_Q)));
                p.setDescription(c.getString(c.getColumnIndexOrThrow(COL_PROD_DESC)));
                list.add(p);
            } while (c.moveToNext());
        }

        c.close();
        return list;
    }

    public int changeProductQuantity(long productId, double delta) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_PROD_CUR_Q + " FROM " + TABLE_PRODUCT +
                " WHERE " + COL_PROD_ID + "=?", new String[]{String.valueOf(productId)});
        if (c.moveToFirst()) {
            double cur = c.getDouble(0);
            double updated = cur + delta;
            ContentValues cv = new ContentValues();
            cv.put(COL_PROD_CUR_Q, updated);
            int result = db.update(TABLE_PRODUCT, cv, COL_PROD_ID + "=?",
                    new String[]{String.valueOf(productId)});
            c.close();
            return result;
        }
        c.close();
        return 0;
    }

    public int deleteProduct(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUCT, COL_PROD_ID + "=?", new String[]{String.valueOf(id)});
    }
}
