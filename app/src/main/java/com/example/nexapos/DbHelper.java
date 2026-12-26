package com.example.nexapos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.List;

/** Offline copy of the products. */
public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) { super(context, "nexapos.db", null, 1); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY, name TEXT, category TEXT, "
                + "sale_price REAL, purchase_price REAL, quantity INTEGER, taxable INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS products");
        onCreate(db);
    }

    /** Deletes the old rows and stores the new list. */
    public void replaceProducts(List<Product> products) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("products", null, null);
        for (Product p : products) {
            ContentValues v = new ContentValues();
            v.put("id", p.getId());
            v.put("name", p.getName());
            v.put("category", p.getCategory());
            v.put("sale_price", p.getSalePrice());
            v.put("purchase_price", p.getPurchasePrice());
            v.put("quantity", p.getQuantity());
            v.put("taxable", p.isTaxable() ? 1 : 0);
            db.insert("products", null, v);
        }
    }

    /** The saved rows in the same JSON form that products.php sends. */
    public String productsAsJson() {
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
        } catch (JSONException e) {
            android.util.Log.d("DbHelper", "Could not read products", e);
        } finally {
            c.close();
        }
        return array.toString();
    }
}
