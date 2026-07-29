package com.example.pawrescue20;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "pawrescue.db";
    public static final String USER_TABLE = "users";
    public static final String REPORT_TABLE = "reports";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 5); // version bump to rebuild DB
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + USER_TABLE +
                " (ID INTEGER PRIMARY KEY AUTOINCREMENT, USERNAME TEXT, PASSWORD TEXT, PHONE TEXT)");

        db.execSQL("CREATE TABLE " + REPORT_TABLE +
                " (ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "USERNAME TEXT, LOCATION TEXT, DATE TEXT, TIME TEXT, " +
                "ANIMAL TEXT, INJURED TEXT, SITUATION TEXT, IMAGE_URI TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + USER_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + REPORT_TABLE);
        onCreate(db);
    }

    // Insert user
    public boolean insertUser(String username, String password, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("USERNAME", username);
        cv.put("PASSWORD", password);
        cv.put("PHONE", phone);
        long result = db.insert(USER_TABLE, null, cv);
        return result != -1;
    }

    // Check login
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + USER_TABLE + " WHERE USERNAME=? AND PASSWORD=?",
                new String[]{username, password});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    // Insert report with username
    public boolean insertReport(String username, String location, String date, String time,
                                String animal, String injured, String situation, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("USERNAME", username);
        cv.put("LOCATION", location);
        cv.put("DATE", date);
        cv.put("TIME", time);
        cv.put("ANIMAL", animal);
        cv.put("INJURED", injured);
        cv.put("SITUATION", situation);
        cv.put("IMAGE_URI", imageUri);
        long result = db.insert(REPORT_TABLE, null, cv);
        return result != -1;
    }

    // Fetch all users
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + USER_TABLE, null);
    }

    // Fetch all reports for a given username
    public Cursor getReportsByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + REPORT_TABLE + " WHERE LOWER(USERNAME)=LOWER(?)",
                new String[]{username.trim()});
    }

    // Check if user has any reports
    public boolean userHasReports(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT 1 FROM " + REPORT_TABLE + " WHERE LOWER(USERNAME)=LOWER(?) LIMIT 1",
                new String[]{username.trim()});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    // Check if any reports exist
    public boolean hasAnyReports() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM " + REPORT_TABLE + " LIMIT 1", null);
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }
}
