package com.devtrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "devtrack.db";
    private static final int DB_VERSION = 1;

    // Tables
    static final String TABLE_USERS = "users";
    static final String TABLE_TECHS = "technologies";
    static final String TABLE_SESSIONS = "study_sessions";
    static final String TABLE_PROJECTS = "projects";
    static final String TABLE_GOALS = "goals";

    // Users columns
    static final String COL_ID = "id";
    static final String COL_NAME = "name";
    static final String COL_EMAIL = "email";
    static final String COL_PASSWORD = "password";
    static final String COL_CREATED_AT = "created_at";

    // Technologies columns
    static final String COL_TECH_NAME = "tech_name";
    static final String COL_CATEGORY = "category";
    static final String COL_LEVEL = "level";
    static final String COL_USER_ID = "user_id";

    // Sessions columns
    static final String COL_TECH_REF = "tech_name";
    static final String COL_DATE = "date";
    static final String COL_MINUTES = "minutes";
    static final String COL_OBSERVATIONS = "observations";

    // Projects columns
    static final String COL_PROJECT_NAME = "project_name";
    static final String COL_DESCRIPTION = "description";
    static final String COL_CONCLUSION_DATE = "conclusion_date";

    // Goals columns
    static final String COL_GOAL_TITLE = "goal_title";
    static final String COL_TARGET_HOURS = "target_hours";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NAME + " TEXT NOT NULL," +
                COL_EMAIL + " TEXT UNIQUE NOT NULL," +
                COL_PASSWORD + " TEXT NOT NULL," +
                COL_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL("CREATE TABLE " + TABLE_TECHS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USER_ID + " INTEGER NOT NULL," +
                COL_TECH_NAME + " TEXT NOT NULL," +
                COL_CATEGORY + " TEXT," +
                COL_LEVEL + " TEXT," +
                "UNIQUE(" + COL_USER_ID + "," + COL_TECH_NAME + "))");

        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USER_ID + " INTEGER NOT NULL," +
                COL_TECH_REF + " TEXT NOT NULL," +
                COL_DATE + " TEXT NOT NULL," +
                COL_MINUTES + " INTEGER NOT NULL," +
                COL_OBSERVATIONS + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PROJECTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USER_ID + " INTEGER NOT NULL," +
                COL_PROJECT_NAME + " TEXT NOT NULL," +
                COL_TECH_REF + " TEXT," +
                COL_DESCRIPTION + " TEXT," +
                COL_CONCLUSION_DATE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_GOALS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USER_ID + " INTEGER NOT NULL," +
                COL_GOAL_TITLE + " TEXT NOT NULL," +
                COL_TARGET_HOURS + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TECHS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROJECTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GOALS);
        onCreate(db);
    }

    // ===================== USER OPERATIONS =====================

    public long registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_EMAIL, email.toLowerCase().trim());
        cv.put(COL_PASSWORD, password);
        try {
            return db.insertOrThrow(TABLE_USERS, null, cv);
        } catch (Exception e) {
            return -1;
        }
    }

    public int[] loginUser(String email, String password) {
        // returns [status, userId]: status 0=ok, 1=not found, 2=wrong password
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_ID, COL_PASSWORD},
                COL_EMAIL + "=?", new String[]{email.toLowerCase().trim()},
                null, null, null);
        if (!c.moveToFirst()) { c.close(); return new int[]{1, -1}; }
        String storedPass = c.getString(c.getColumnIndexOrThrow(COL_PASSWORD));
        int userId = c.getInt(c.getColumnIndexOrThrow(COL_ID));
        c.close();
        if (!storedPass.equals(password)) return new int[]{2, -1};
        return new int[]{0, userId};
    }

    public String[] getUserById(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_NAME, COL_EMAIL, COL_CREATED_AT},
                COL_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (!c.moveToFirst()) { c.close(); return null; }
        String[] result = {c.getString(0), c.getString(1), c.getString(2)};
        c.close();
        return result;
    }

    public boolean updateUserName(int userId, String newName) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, newName);
        return db.update(TABLE_USERS, cv, COL_ID + "=?", new String[]{String.valueOf(userId)}) > 0;
    }

    // ===================== TECHNOLOGY OPERATIONS =====================

    public long addTechnology(int userId, String name, String category, String level) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, userId);
        cv.put(COL_TECH_NAME, name.trim());
        cv.put(COL_CATEGORY, category);
        cv.put(COL_LEVEL, level);
        try {
            return db.insertOrThrow(TABLE_TECHS, null, cv);
        } catch (Exception e) {
            return -1; // duplicate
        }
    }

    public List<String[]> getTechnologies(int userId) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TECHS,
                new String[]{COL_ID, COL_TECH_NAME, COL_CATEGORY, COL_LEVEL},
                COL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_TECH_NAME + " ASC");
        while (c.moveToNext()) {
            list.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3)});
        }
        c.close();
        return list;
    }

    public boolean deleteTechnology(int techId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TECHS, COL_ID + "=?", new String[]{String.valueOf(techId)}) > 0;
    }

    // ===================== SESSION OPERATIONS =====================

    public long addSession(int userId, String tech, String date, int minutes, String obs) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, userId);
        cv.put(COL_TECH_REF, tech);
        cv.put(COL_DATE, date);
        cv.put(COL_MINUTES, minutes);
        cv.put(COL_OBSERVATIONS, obs);
        return db.insert(TABLE_SESSIONS, null, cv);
    }

    public List<String[]> getSessions(int userId) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_SESSIONS,
                new String[]{COL_ID, COL_TECH_REF, COL_DATE, COL_MINUTES, COL_OBSERVATIONS},
                COL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_DATE + " DESC");
        while (c.moveToNext()) {
            list.add(new String[]{
                    c.getString(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4)
            });
        }
        c.close();
        return list;
    }

    public boolean deleteSession(int sessionId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_SESSIONS, COL_ID + "=?", new String[]{String.valueOf(sessionId)}) > 0;
    }

    public int getTotalMinutes(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(minutes) FROM " + TABLE_SESSIONS +
                " WHERE user_id=?", new String[]{String.valueOf(userId)});
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public int getMinutesThisWeek(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(minutes) FROM " + TABLE_SESSIONS +
                " WHERE user_id=? AND date >= date('now', '-7 days')",
                new String[]{String.valueOf(userId)});
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public int getMinutesToday(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(minutes) FROM " + TABLE_SESSIONS +
                " WHERE user_id=? AND date = date('now')",
                new String[]{String.valueOf(userId)});
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public List<String[]> getTopTechnologies(int userId) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT tech_name, SUM(minutes) as total FROM " + TABLE_SESSIONS +
                " WHERE user_id=? GROUP BY tech_name ORDER BY total DESC LIMIT 5",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            list.add(new String[]{c.getString(0), String.valueOf(c.getInt(1))});
        }
        c.close();
        return list;
    }

    // ===================== PROJECT OPERATIONS =====================

    public long addProject(int userId, String name, String tech, String desc, String date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, userId);
        cv.put(COL_PROJECT_NAME, name.trim());
        cv.put(COL_TECH_REF, tech);
        cv.put(COL_DESCRIPTION, desc);
        cv.put(COL_CONCLUSION_DATE, date);
        return db.insert(TABLE_PROJECTS, null, cv);
    }

    public List<String[]> getProjects(int userId) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_PROJECTS,
                new String[]{COL_ID, COL_PROJECT_NAME, COL_TECH_REF, COL_DESCRIPTION, COL_CONCLUSION_DATE},
                COL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(new String[]{
                    c.getString(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4)
            });
        }
        c.close();
        return list;
    }

    public boolean deleteProject(int projectId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_PROJECTS, COL_ID + "=?", new String[]{String.valueOf(projectId)}) > 0;
    }

    // ===================== GOAL OPERATIONS =====================

    public long addGoal(int userId, String title, int targetHours) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID, userId);
        cv.put(COL_GOAL_TITLE, title.trim());
        cv.put(COL_TARGET_HOURS, targetHours);
        return db.insert(TABLE_GOALS, null, cv);
    }

    public List<String[]> getGoals(int userId) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_GOALS,
                new String[]{COL_ID, COL_GOAL_TITLE, COL_TARGET_HOURS},
                COL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(new String[]{c.getString(0), c.getString(1), c.getString(2)});
        }
        c.close();
        return list;
    }

    public boolean deleteGoal(int goalId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_GOALS, COL_ID + "=?", new String[]{String.valueOf(goalId)}) > 0;
    }
}