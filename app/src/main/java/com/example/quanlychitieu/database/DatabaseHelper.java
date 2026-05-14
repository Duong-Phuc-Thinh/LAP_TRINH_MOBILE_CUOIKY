package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.models.User;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "expense_manager.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    // Transactions Table
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COLUMN_TRANS_ID = "id";
    public static final String COLUMN_TRANS_TITLE = "title";
    public static final String COLUMN_TRANS_AMOUNT = "amount";
    public static final String COLUMN_TRANS_TYPE = "type";
    public static final String COLUMN_TRANS_CATEGORY = "category";
    public static final String COLUMN_TRANS_NOTE = "note";
    public static final String COLUMN_TRANS_DATE = "date";
    public static final String COLUMN_TRANS_USER_ID = "userId";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT,"
                + COLUMN_PASSWORD + " TEXT" + ")";

        String CREATE_TRANS_TABLE = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TRANS_TITLE + " TEXT,"
                + COLUMN_TRANS_AMOUNT + " REAL,"
                + COLUMN_TRANS_TYPE + " TEXT,"
                + COLUMN_TRANS_CATEGORY + " TEXT,"
                + COLUMN_TRANS_NOTE + " TEXT,"
                + COLUMN_TRANS_DATE + " TEXT,"
                + COLUMN_TRANS_USER_ID + " INTEGER" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_TRANS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // --- User Operations ---

    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public int checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?" + " AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int userId = -1;
        if (cursor != null && cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
        }
        return userId;
    }

    // --- Transaction Operations ---

    public long addTransaction(Transaction trans) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANS_TITLE, trans.getTitle());
        values.put(COLUMN_TRANS_AMOUNT, trans.getAmount());
        values.put(COLUMN_TRANS_TYPE, trans.getType());
        values.put(COLUMN_TRANS_CATEGORY, trans.getCategory());
        values.put(COLUMN_TRANS_NOTE, trans.getNote());
        values.put(COLUMN_TRANS_DATE, trans.getDate());
        values.put(COLUMN_TRANS_USER_ID, trans.getUserId());
        return db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public List<Transaction> getAllTransactions(int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TRANSACTIONS, null, COLUMN_TRANS_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, COLUMN_TRANS_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Transaction t = new Transaction();
                t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TRANS_ID)));
                t.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_TITLE)));
                t.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TRANS_AMOUNT)));
                t.setType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_TYPE)));
                t.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_CATEGORY)));
                t.setNote(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_NOTE)));
                t.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_DATE)));
                t.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TRANS_USER_ID)));
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int updateTransaction(Transaction trans) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANS_TITLE, trans.getTitle());
        values.put(COLUMN_TRANS_AMOUNT, trans.getAmount());
        values.put(COLUMN_TRANS_TYPE, trans.getType());
        values.put(COLUMN_TRANS_CATEGORY, trans.getCategory());
        values.put(COLUMN_TRANS_NOTE, trans.getNote());
        values.put(COLUMN_TRANS_DATE, trans.getDate());
        return db.update(TABLE_TRANSACTIONS, values, COLUMN_TRANS_ID + " = ?",
                new String[]{String.valueOf(trans.getId())});
    }

    public void deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COLUMN_TRANS_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
