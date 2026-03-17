package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ChatManager.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE_CONTACTS = "contacts";
    public static final String COL_CONTACT_ID = "id";
    public static final String COL_CONTACT_NAME = "name";
    public static final String COL_CONTACT_PHONE = "phone";

    public static final String TABLE_GROUPS = "chat_groups";
    public static final String COL_GROUP_ID = "id";
    public static final String COL_GROUP_NAME = "name";

    public static final String TABLE_GROUP_MEMBERS = "group_members";
    public static final String COL_MEMBER_GROUP_ID = "group_id";
    public static final String COL_MEMBER_CONTACT_ID = "contact_id";

    public static final String TABLE_MESSAGES = "messages";
    public static final String COL_MSG_ID = "id";
    public static final String COL_MSG_GROUP_ID = "group_id";
    public static final String COL_MSG_SENDER = "sender";
    public static final String COL_MSG_CONTENT = "content";
    public static final String COL_MSG_TIME = "time";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CONTACTS + " (" +
                COL_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CONTACT_NAME + " TEXT NOT NULL, " +
                COL_CONTACT_PHONE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_GROUPS + " (" +
                COL_GROUP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_GROUP_NAME + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_GROUP_MEMBERS + " (" +
                COL_MEMBER_GROUP_ID + " INTEGER, " +
                COL_MEMBER_CONTACT_ID + " INTEGER, " +
                "PRIMARY KEY (" + COL_MEMBER_GROUP_ID + ", " + COL_MEMBER_CONTACT_ID + "), " +
                "FOREIGN KEY (" + COL_MEMBER_GROUP_ID + ") REFERENCES " + TABLE_GROUPS + "(" + COL_GROUP_ID + "), " +
                "FOREIGN KEY (" + COL_MEMBER_CONTACT_ID + ") REFERENCES " + TABLE_CONTACTS + "(" + COL_CONTACT_ID + "))");

        db.execSQL("CREATE TABLE " + TABLE_MESSAGES + " (" +
                COL_MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MSG_GROUP_ID + " INTEGER, " +
                COL_MSG_SENDER + " TEXT NOT NULL, " +
                COL_MSG_CONTENT + " TEXT NOT NULL, " +
                COL_MSG_TIME + " TEXT)");

        insertSampleData(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        String[] names = {"Nguyen Van A", "Tran Thi B", "Le Van C", "Pham Thi D", "Hoang Van E"};
        String[] phones = {"0901234567", "0912345678", "0923456789", "0934567890", "0945678901"};
        for (int i = 0; i < names.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CONTACT_NAME, names[i]);
            cv.put(COL_CONTACT_PHONE, phones[i]);
            db.insert(TABLE_CONTACTS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GROUP_MEMBERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GROUPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    // ---- CONTACTS ----
    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_CONTACTS + " ORDER BY " + COL_CONTACT_NAME, null);
        while (c.moveToNext()) {
            list.add(new Contact(
                    c.getInt(c.getColumnIndexOrThrow(COL_CONTACT_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_PHONE))
            ));
        }
        c.close();
        return list;
    }

    // NEW: tìm contact theo tên (để lấy id của user hiện tại)
    public Contact getContactByName(String name) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_CONTACTS + " WHERE " + COL_CONTACT_NAME + " = ?",
                new String[]{name});
        Contact contact = null;
        if (c.moveToFirst()) {
            contact = new Contact(
                    c.getInt(c.getColumnIndexOrThrow(COL_CONTACT_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_PHONE))
            );
        }
        c.close();
        return contact;
    }

    // ---- GROUPS ----
    public long createGroup(String name, List<Integer> contactIds) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put(COL_GROUP_NAME, name);
            long groupId = db.insert(TABLE_GROUPS, null, cv);
            for (int contactId : contactIds) {
                ContentValues mcv = new ContentValues();
                mcv.put(COL_MEMBER_GROUP_ID, groupId);
                mcv.put(COL_MEMBER_CONTACT_ID, contactId);
                db.insert(TABLE_GROUP_MEMBERS, null, mcv);
            }
            db.setTransactionSuccessful();
            return groupId;
        } finally {
            db.endTransaction();
        }
    }

    // NEW: chỉ lấy nhóm mà user này là thành viên
    public List<Group> getGroupsForUser(String userName) {
        List<Group> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT g.id, g.name, COUNT(m2.contact_id) as member_count " +
                        "FROM " + TABLE_GROUPS + " g " +
                        "INNER JOIN " + TABLE_GROUP_MEMBERS + " m1 ON g.id = m1.group_id " +
                        "INNER JOIN " + TABLE_CONTACTS + " c ON m1.contact_id = c.id " +
                        "LEFT JOIN " + TABLE_GROUP_MEMBERS + " m2 ON g.id = m2.group_id " +
                        "WHERE c.name = ? " +
                        "GROUP BY g.id ORDER BY g.name",
                new String[]{userName});
        while (c.moveToNext()) {
            list.add(new Group(
                    c.getInt(c.getColumnIndexOrThrow(COL_GROUP_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_GROUP_NAME)),
                    c.getInt(c.getColumnIndexOrThrow("member_count"))
            ));
        }
        c.close();
        return list;
    }

    public List<Contact> getGroupMembers(int groupId) {
        List<Contact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT c.* FROM " + TABLE_CONTACTS + " c " +
                        "INNER JOIN " + TABLE_GROUP_MEMBERS + " m ON c.id = m.contact_id " +
                        "WHERE m.group_id = ?", new String[]{String.valueOf(groupId)});
        while (c.moveToNext()) {
            list.add(new Contact(
                    c.getInt(c.getColumnIndexOrThrow(COL_CONTACT_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_CONTACT_PHONE))
            ));
        }
        c.close();
        return list;
    }

    // ---- MESSAGES ----
    public void saveMessage(int groupId, String sender, String content, String time) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MSG_GROUP_ID, groupId);
        cv.put(COL_MSG_SENDER, sender);
        cv.put(COL_MSG_CONTENT, content);
        cv.put(COL_MSG_TIME, time);
        db.insert(TABLE_MESSAGES, null, cv);
    }

    public List<Message> getMessages(int groupId) {
        List<Message> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_MESSAGES + " WHERE " + COL_MSG_GROUP_ID + " = ? ORDER BY " + COL_MSG_ID,
                new String[]{String.valueOf(groupId)});
        while (c.moveToNext()) {
            list.add(new Message(
                    c.getInt(c.getColumnIndexOrThrow(COL_MSG_ID)),
                    c.getInt(c.getColumnIndexOrThrow(COL_MSG_GROUP_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_MSG_SENDER)),
                    c.getString(c.getColumnIndexOrThrow(COL_MSG_CONTENT)),
                    c.getString(c.getColumnIndexOrThrow(COL_MSG_TIME))
            ));
        }
        c.close();
        return list;
    }
}