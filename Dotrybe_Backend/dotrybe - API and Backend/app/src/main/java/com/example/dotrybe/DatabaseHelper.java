package com.example.dotrybe;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.dotrybe.model.AdminUser;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dotrybe.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT, phone TEXT, status TEXT, bookings INTEGER)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // simple drop+create for now
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    public List<AdminUser> getAllUsers() {
        List<AdminUser> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id,name,email,phone,status,bookings FROM users ORDER BY name", null);
        if (c != null) {
            while (c.moveToNext()) {
                String id = String.valueOf(c.getInt(0));
                String name = c.getString(1);
                String email = c.getString(2);
                String phone = c.getString(3);
                String status = c.getString(4);
                int bookings = c.getInt(5);
                list.add(new AdminUser(id, name, email, phone, status, bookings));
            }
            c.close();
        }
        return list;
    }

    public long insertUser(String name, String email, String phone, String status, int bookings) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("email", email);
        cv.put("phone", phone);
        cv.put("status", status);
        cv.put("bookings", bookings);
        return db.insert("users", null, cv);
    }

    public int getUserCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(1) FROM users", null);
        int count = 0;
        if (c != null) {
            if (c.moveToFirst()) count = c.getInt(0);
            c.close();
        }
        return count;
    }
}
