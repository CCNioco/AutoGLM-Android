package com.example.autoglm;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 历史记录数据库
 */
public class HistoryDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "autoglm_history.db";
    private static final int DB_VERSION = 2;
    private static final String TABLE_NAME = "history";
    private static final String COL_ID = "id";
    private static final String COL_TYPE = "type";
    private static final String COL_CONTENT = "content";
    private static final String COL_TIMESTAMP = "timestamp";

    public HistoryDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " INTEGER, " +
                COL_CONTENT + " TEXT, " +
                COL_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /**
     * 添加一条消息
     */
    public void addMessage(int type, String content) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_CONTENT, content);
        db.insert(TABLE_NAME, null, values);
    }

    /**
     * 获取所有历史记录
     */
    public List<ChatMessage> getAllMessages() {
        List<ChatMessage> messages = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME,
                new String[]{COL_TYPE, COL_CONTENT, COL_TIMESTAMP},
                null, null, null, null, COL_ID + " ASC");
        while (cursor.moveToNext()) {
            int type = cursor.getInt(0);
            String content = cursor.getString(1);
            messages.add(new ChatMessage(type, content));
        }
        cursor.close();
        return messages;
    }

    /**
     * 清空所有历史记录
     */
    public void clearAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
    }
}
