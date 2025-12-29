package com.example.studentmanagementapplication.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.studentmanagementapplication.model.Student

class StudentDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "student_management.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "students"

        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_ADDRESS = "address"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_ID TEXT PRIMARY KEY,"
                + "$COLUMN_NAME TEXT,"
                + "$COLUMN_PHONE TEXT,"
                + "$COLUMN_ADDRESS TEXT)")
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Get all students
    fun getAllStudents(): MutableList<Student> {
        val studentList = mutableListOf<Student>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
                val address = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS))

                studentList.add(Student(id, name, phone, address))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return studentList
    }

    // Add student
    fun addStudent(student: Student): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_ID, student.id)
        values.put(COLUMN_NAME, student.name)
        values.put(COLUMN_PHONE, student.phone)
        values.put(COLUMN_ADDRESS, student.address)

        val result = db.insert(TABLE_NAME, null, values)
        db.close()
        return result
    }

    // Update student
    fun updateStudent(originalId: String, student: Student): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_ID, student.id)
        values.put(COLUMN_NAME, student.name)
        values.put(COLUMN_PHONE, student.phone)
        values.put(COLUMN_ADDRESS, student.address)

        val result = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(originalId))
        db.close()
        return result
    }

    // Delete student
    fun deleteStudent(id: String): Int {
        val db = this.writableDatabase
        val result = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id))
        db.close()
        return result
    }
}