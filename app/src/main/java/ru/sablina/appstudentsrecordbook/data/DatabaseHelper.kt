package ru.sablina.appstudentsrecordbook.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import ru.sablina.appstudentsrecordbook.data.Subject

class DatabaseHelper(context: Context): SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object{
        private const val DATABASE_NAME = "student_gradle_book.db"

        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
            id integer primary key autoincrement,
            login text unique not null,
            password_hash text not null
            )
        """)

        db.execSQL("""
            CREATE TABLE subjects (
            id integer primary key autoincrement,
            user_id integer not null,
            semester integer not null,
            name text not null,
            teacher text not null,
            grade_type text not null,
            grade text,
            foreign key(user_id) references users(id) on delete cascade
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("Drop table if exists subjects")
        db.execSQL("Drop table if exists users")
        onCreate(db)
    }

    fun registerUser(login: String, passwordHash: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("login", login)
            put("password_hash", passwordHash)
        }
        return try {
            db.insertOrThrow("users", null, values)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun loginUser(login: String, passwordHash: String): Int {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("id"),
            "login = ? and password_hash = ?",
            arrayOf(login, passwordHash),
            null,
            null,
            null
        )
        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            -1
        }.also { cursor.close()}
    }
    fun getSubjects(userId: Int, semester: Int): List<Subject> {
        val subjects = mutableListOf<Subject>()
        val db = readableDatabase
        val cursor = db.query(
            "subjects",
            null, //все колонки
            "user_id = ? AND semester = ?",
            arrayOf(userId.toString(), semester.toString()),
            null, null,
            "name ASC" //по алфавиту
        )
        while (cursor.moveToNext()) {
            val subject = Subject(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                semester = cursor.getInt(cursor.getColumnIndexOrThrow("semester")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                gradeType = cursor.getString(cursor.getColumnIndexOrThrow("grade_type")),
                grade = cursor.getString(cursor.getColumnIndexOrThrow("grade"))
            )
            subjects.add(subject)
        }
        cursor.close()
        return subjects
    }
    fun addSubject(subject: Subject): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("user_id", subject.userId)
            put("semester", subject.semester)
            put("name", subject.name)
            put("teacher", subject.teacher)
            put("grade_type", subject.gradeType)
            put("grade", subject.grade)
        }
        return db.insert("subjects", null, values) != -1L
    }

    fun updateSubject(subject: Subject): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", subject.name)
            put("teacher", subject.teacher)
            put("grade_type", subject.gradeType)
            put("grade", subject.grade)
        }
        return db.update("subjects", values, "id = ?", arrayOf(subject.id.toString())) > 0
    }
    fun deleteSubject(subjectId: Int): Boolean {
        val db = writableDatabase
        // delete возвращает количество удалённых строк
        return db.delete("subjects", "id = ?", arrayOf(subjectId.toString())) > 0
    }
}
