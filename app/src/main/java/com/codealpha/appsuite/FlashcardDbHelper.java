package com.codealpha.appsuite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class FlashcardDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "flashcards.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "flashcards";
    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_QUESTION = "question";
    private static final String COLUMN_ANSWER = "answer";

    public FlashcardDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_QUESTION + " TEXT, " +
                COLUMN_ANSWER + " TEXT)";
        db.execSQL(CREATE_TABLE);

        // Prepopulate database with default items
        prepopulate(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    private void prepopulate(SQLiteDatabase db) {
        insertDefaultCard(db, "What is the capital of France?", "Paris");
        insertDefaultCard(db, "Who painted the Mona Lisa?", "Leonardo da Vinci");
        insertDefaultCard(db, "What is the powerhouse of the cell?", "Mitochondria");
        insertDefaultCard(db, "What is the largest planet in our solar system?", "Jupiter");
        insertDefaultCard(db, "Which programming language is predominantly used for Android development?", "Kotlin (previously Java)");
    }

    private void insertDefaultCard(SQLiteDatabase db, String q, String a) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_QUESTION, q);
        values.put(COLUMN_ANSWER, a);
        db.insert(TABLE_NAME, null, values);
    }

    // CRUD: Read all
    public List<Flashcard> getAllFlashcards() {
        List<Flashcard> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String question = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION));
                String answer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANSWER));
                list.add(new Flashcard(id, question, answer));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // CRUD: Add
    public long addFlashcard(String question, String answer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_QUESTION, question);
        values.put(COLUMN_ANSWER, answer);
        return db.insert(TABLE_NAME, null, values);
    }

    // CRUD: Update
    public int updateFlashcard(long id, String question, String answer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_QUESTION, question);
        values.put(COLUMN_ANSWER, answer);
        return db.update(TABLE_NAME, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // CRUD: Delete
    public void deleteFlashcard(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
