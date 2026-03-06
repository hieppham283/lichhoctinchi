package com.lichhoctinchi.SQLite;

import static com.lichhoctinchi.GlobalLibrary.millisPerDay;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.lichhoctinchi.Model.Subject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "creditClass";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "subject";

    private static final String KEY_ID = "id";
    private static final String KEY_TIME = "time";
    private static final String KEY_CLASSNAME = "class_name";
    private static final String KEY_CREDITCLASSNAME = "credit_class_name";
    private static final String KEY_ROOM = "room";

    private SQLiteDatabase db;

    public DbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String create_subject_table = String.format("CREATE TABLE %s(%s INTEGER PRIMARY KEY, %s INTEGER, %s TEXT, %s TEXT, %s TEXT)", TABLE_NAME, KEY_ID, KEY_TIME, KEY_CLASSNAME, KEY_CREDITCLASSNAME, KEY_ROOM);
        sqLiteDatabase.execSQL(create_subject_table);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        String drop_subject_table = String.format("DROP TABLE IF EXISTS %s", TABLE_NAME);
        sqLiteDatabase.execSQL(drop_subject_table);

        onCreate(sqLiteDatabase);
    }

    public void addSubject(Subject subject) {
        db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(KEY_TIME, subject.getTime());
        values.put(KEY_CLASSNAME, subject.getClassName());
        values.put(KEY_CREDITCLASSNAME, subject.getCreditClassName());
        values.put(KEY_ROOM, subject.getRoom());

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    public void addSubjects(String className, String creditClassName, String room, int dOW, int lesson, String[] date1, String[] date2) {
        int hour = getHour(lesson);
        int minute = getMinute(lesson);
        Date d1 = new Date(Integer.parseInt(date1[2]) - 1900, Integer.parseInt(date1[1]) - 1, Integer.parseInt(date1[0]), hour, minute, 0);
        Date d2 = new Date(Integer.parseInt(date2[2]) - 1900, Integer.parseInt(date2[1]) - 1, Integer.parseInt(date2[0]), hour, minute, 0);
        int dOWGap = dOW - d1.getDay();
        if (dOWGap < 0) dOWGap += 7;
        long time1 = d1.getTime() + dOWGap * millisPerDay;
        long time2 = d2.getTime();

        for (long i = time1; i <= time2; i += millisPerDay * 7) {
            Subject subject = new Subject(0, i, className, creditClassName, room);
            addSubject(subject);
        }
    }

    private int getHour(int lesson) {
        switch (lesson) {
            case 0:
                return 7;
            case 1:
                return 9;
            case 2:
                return 13;
            case 3:
                return 15;
            default:
                return 18;
        }
    }

    private int getMinute(int lesson) {
        switch (lesson) {
            case 0:
            case 2:
                return 0;
            case 1:
            case 3:
                return 35;
            default:
                return 15;
        }
    }

    public Subject getSubject(int id) {
        db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_NAME, null, KEY_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null)
            cursor.moveToFirst();
        Subject subject = new Subject(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getString(3), cursor.getString(4));
        cursor.close();
        return subject;
    }

    public ArrayList<Subject> getAllSubject() {
        ArrayList<Subject> subjectList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_NAME;

        db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();

        while (!cursor.isAfterLast()) {
            Subject subject = new Subject(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getString(3), cursor.getString(4));
            subjectList.add(subject);
            cursor.moveToNext();
        }
        cursor.close();
        return subjectList;
    }

    public void deleteSubject(int id) {
        db = this.getWritableDatabase();
        db.delete(TABLE_NAME, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteAllSubject() {
        db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_NAME);
        db.close();
    }

    public long getNextSubjectID() {
        long id = 0, min;
        long time = Calendar.getInstance().getTime().getTime();
        min = Long.MAX_VALUE;
        db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME;

        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null)
            cursor.moveToFirst();

        while (!cursor.isAfterLast()) {
            if (cursor.getLong(1) > time && cursor.getLong(1) < min) {
                id = cursor.getLong(0);
                min = cursor.getLong(1);
            }
            cursor.moveToNext();
        }

        cursor.close();
        return id;
    }
}
