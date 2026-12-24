package com.example.nexapos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Offline copy of the products. */
public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) {
        super(context, "nexa.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) { // runs once, when the database is first made
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY, name TEXT, category TEXT, "
                + "sale_price REAL, purchase_price REAL, quantity INTEGER, taxable INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { // version number raised
        db.execSQL("DROP TABLE IF EXISTS products");
        onCreate(db);
    }

    /** Deletes the old rows and stores the new list. */
    public void saveProducts(JSONArray array) throws JSONException {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("products", null, null);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                ContentValues v = new ContentValues();
                v.put("id", o.optInt("id"));
                v.put("name", o.optString("name"));
                v.put("category", o.optString("category"));
                v.put("sale_price", o.optDouble("sale_price", 0));
                v.put("purchase_price", o.optDouble("purchase_price", 0));
                v.put("quantity", o.optInt("quantity"));
                v.put("taxable", o.optBoolean("taxable") ? 1 : 0);
                db.insert("products", null, v);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Returns the saved rows in the same JSON form as products.php. */
    public String readProducts() {
        JSONArray array = new JSONArray();
        Cursor c = getReadableDatabase().query("products", null, null, null, null, null, "id");
        try {
            while (c.moveToNext()) {
                JSONObject o = new JSONObject();
                o.put("id", c.getInt(c.getColumnIndexOrThrow("id")));
                o.put("name", c.getString(c.getColumnIndexOrThrow("name")));
                o.put("category", c.getString(c.getColumnIndexOrThrow("category")));
                o.put("sale_price", c.getDouble(c.getColumnIndexOrThrow("sale_price")));
                o.put("purchase_price", c.getDouble(c.getColumnIndexOrThrow("purchase_price")));
                o.put("quantity", c.getInt(c.getColumnIndexOrThrow("quantity")));
                o.put("taxable", c.getInt(c.getColumnIndexOrThrow("taxable")) == 1);
                array.put(o);
            }
        } catch (JSONException ignored) {
        } finally {
            c.close();
        }
        return array.toString();
    }
}
