package com.example.bytestory.todo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    private static final String TABLE_NAME = "ToDo_Table";
    private static final String COL1 = "ID";
    private static final String COL2 = "Name";
    private static final String COL3 = "Date";
    private static final String COL4 = "Time";

    public DatabaseHelper(Context context) {
        super(context, TABLE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + "("
                + COL1 + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL2 + " TEXT NOT NULL, "
                + COL3 + " DATE, "
                + COL4 + " TIME" + ");";
        Log.d(TAG, "Creating table " + createTable);
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    //Insert data into database
    public boolean insertData(String item, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL2, item);
        contentValues.put(COL3, date);
        contentValues.put(COL4, time);
        Log.d(TAG, "insertData: Inserting " + item + " to " + TABLE_NAME);
        long result = db.insert(TABLE_NAME, null, contentValues);
        db.close();
        return result != -1;
    }

    //Delete data from database
    public void deleteData(String name, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            String query = "DELETE FROM " + TABLE_NAME + " WHERE " +
                    COL2 + "= '" + name + "'" +
                    " AND " + COL3 + "= '" + date + "'" +
                    " AND " + COL4 + "= '" + time + "'";
            db.execSQL(query);
            Log.d(TAG, "deleteItem: " + query);
            Log.d(TAG, "deleteData: Deleted " + name + " from database");
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    //    Update Method
    public boolean updateTask(int id, String newTitle, String newDate, String newTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL2, newTitle);
        cv.put(COL3, newDate);
        cv.put(COL4, newTime);

        int rows = db.update(TABLE_NAME, cv, COL1 + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    //Fetch all data from database
    public ArrayList<DataModel> getAllData() {
        ArrayList<DataModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String[] cols = { COL1, COL2, COL3, COL4 }; // COL1=id, COL2=title, COL3=date, COL4=time
        Cursor c = db.query(TABLE_NAME, cols, null, null, null, null, COL1 + " DESC");
        try {
            int ixId = c.getColumnIndexOrThrow(COL1);
            int ixTitle = c.getColumnIndexOrThrow(COL2);
            int ixDate = c.getColumnIndexOrThrow(COL3);
            int ixTime = c.getColumnIndexOrThrow(COL4);
            while (c.moveToNext()) {
                list.add(new DataModel(
                        c.getInt(ixId),
                        c.getString(ixTitle),
                        c.getString(ixDate),
                        c.getString(ixTime)
                ));
            }
        } finally {
            c.close();
            db.close();
        }
        return list;
    }

}
