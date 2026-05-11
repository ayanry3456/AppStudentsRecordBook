package ru.sablina.appstudentsrecordbook.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "student_grade_book.db"
        private const val DATABASE_VERSION = 8
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                login TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'student',
                full_name TEXT,
                group_name TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE subjects (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                teacher TEXT NOT NULL,
                semester INTEGER NOT NULL,
                grade_type TEXT NOT NULL,
                grade TEXT NOT NULL
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS subjects")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    fun registerUser(login: String, passwordHash: String, role: String = "student", fullName: String = "", groupName: String = ""): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("login", login)
            put("password_hash", passwordHash)
            put("role", role)
            put("full_name", fullName)
            put("group_name", groupName)
        }
        return try {
            db.insertOrThrow("users", null, values)
            true
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Registration error", e)
            false
        }
    }

    fun loginUser(login: String, passwordHash: String): Int {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("id"),
            "login = ? AND password_hash = ?",
            arrayOf(login, passwordHash),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            -1
        }.also { cursor.close() }
    }

    fun getUserRole(userId: Int): String {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("role"),
            "id = ?",
            arrayOf(userId.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            cursor.getString(0)
        } else {
            "student"
        }.also { cursor.close() }
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            null,
            "id = ?",
            arrayOf(userId.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                login = cursor.getString(cursor.getColumnIndexOrThrow("login")),
                passwordHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                role = cursor.getString(cursor.getColumnIndexOrThrow("role")),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name")),
                groupName = cursor.getString(cursor.getColumnIndexOrThrow("group_name"))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun getAllSubjectsForSemester(semester: Int): List<Subject> {
        val subjects = mutableListOf<Subject>()
        val db = readableDatabase
        val cursor = db.query(
            "subjects",
            null,
            "semester = ?",
            arrayOf(semester.toString()),
            null, null,
            "name ASC"
        )
        while (cursor.moveToNext()) {
            subjects.add(
                Subject(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                    semester = cursor.getInt(cursor.getColumnIndexOrThrow("semester")),
                    gradeType = cursor.getString(cursor.getColumnIndexOrThrow("grade_type")),
                    grade = cursor.getString(cursor.getColumnIndexOrThrow("grade"))
                )
            )
        }
        cursor.close()
        return subjects
    }

    fun getSubjectById(subjectId: Int): Subject? {
        val db = readableDatabase
        val cursor = db.query(
            "subjects",
            null,
            "id = ?",
            arrayOf(subjectId.toString()),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            Subject(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                semester = cursor.getInt(cursor.getColumnIndexOrThrow("semester")),
                gradeType = cursor.getString(cursor.getColumnIndexOrThrow("grade_type")),
                grade = cursor.getString(cursor.getColumnIndexOrThrow("grade"))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun addSubject(subject: Subject): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", subject.name)
            put("teacher", subject.teacher)
            put("semester", subject.semester)
            put("grade_type", subject.gradeType)
            put("grade", subject.grade)
        }
        val result = db.insert("subjects", null, values)
        Log.d("DatabaseHelper", "insert result: $result")
        return result != -1L
    }

    fun updateSubject(subject: Subject): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", subject.name)
            put("teacher", subject.teacher)
            put("semester", subject.semester)
            put("grade_type", subject.gradeType)
            put("grade", subject.grade)
        }
        return db.update("subjects", values, "id = ?", arrayOf(subject.id.toString())) > 0
    }

    fun deleteSubject(subjectId: Int): Boolean {
        val db = writableDatabase
        return db.delete("subjects", "id = ?", arrayOf(subjectId.toString())) > 0
    }
}