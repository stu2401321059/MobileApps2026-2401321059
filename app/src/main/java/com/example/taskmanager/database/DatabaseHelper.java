
package com.example.taskmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.taskmanager.models.Task;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TaskManager.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "Tasks";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + " (" +
                "task_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "category TEXT, " +
                "priority TEXT, " +
                "due_date TEXT, " +
                "is_completed INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // CREATE
    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("category", task.getCategory());
        values.put("priority", task.getPriority());
        values.put("due_date", task.getDueDate());
        values.put("is_completed", task.isCompleted() ? 1 : 0);

        return db.insert(TABLE_TASKS, null, values);
    }

    // READ - всички задачи
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " ORDER BY task_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(cursor.getColumnIndexOrThrow("task_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                        cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1
                );

                tasks.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return tasks;
    }

    // READ - задача по ID
    public Task getTaskById(int taskId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                "task_id = ?",
                new String[]{String.valueOf(taskId)},
                null, null, null
        );

        Task task = null;

        if (cursor.moveToFirst()) {
            task = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow("task_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("category")),
                    cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                    cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1
            );
        }

        cursor.close();
        return task;
    }

    // UPDATE
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("category", task.getCategory());
        values.put("priority", task.getPriority());
        values.put("due_date", task.getDueDate());
        values.put("is_completed", task.isCompleted() ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                "task_id = ?",
                new String[]{String.valueOf(task.getTaskId())}
        );
    }

    // DELETE
    public int deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_TASKS,
                "task_id = ?",
                new String[]{String.valueOf(taskId)}
        );
    }
}