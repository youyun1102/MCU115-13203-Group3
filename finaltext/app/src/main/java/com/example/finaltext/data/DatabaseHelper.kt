package com.example.finaltext.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 2
        const val DATABASE_NAME = "CampusBookTrade.db"
        
        // Focus Timer Table
        const val TABLE_FOCUS = "focus_records"
        const val COLUMN_ID = "_id"
        const val COLUMN_STUDENT_ID = "student_id"
        const val COLUMN_MINUTES = "minutes"
        
        // Page Usage Logs Table
        const val TABLE_USAGE = "page_usage_logs"
        const val COLUMN_PAGE_NAME = "page_name"
        const val COLUMN_DURATION = "duration_seconds"
        
        // Feedback Table
        const val TABLE_FEEDBACK = "feedbacks"
        const val COLUMN_FEEDBACK_TEXT = "feedback_text"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createFocusTable = ("CREATE TABLE $TABLE_FOCUS ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_STUDENT_ID TEXT, "
                + "$COLUMN_MINUTES INTEGER)")
        db.execSQL(createFocusTable)

        val createFeedbackTable = ("CREATE TABLE $TABLE_FEEDBACK ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_STUDENT_ID TEXT, "
                + "$COLUMN_FEEDBACK_TEXT TEXT)")
        db.execSQL(createFeedbackTable)
        
        val createUsageTable = ("CREATE TABLE $TABLE_USAGE ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_PAGE_NAME TEXT, "
                + "$COLUMN_DURATION INTEGER)")
        db.execSQL(createUsageTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOCUS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FEEDBACK")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USAGE")
        onCreate(db)
    }

    fun addFocusRecord(studentId: String, minutes: Int) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STUDENT_ID, studentId)
            put(COLUMN_MINUTES, minutes)
        }
        db.insert(TABLE_FOCUS, null, values)
        db.close()
    }

    fun getTotalFocusMinutes(studentId: String): Int {
        var total = 0
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT SUM($COLUMN_MINUTES) FROM $TABLE_FOCUS WHERE $COLUMN_STUDENT_ID = ?", arrayOf(studentId))
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return total
    }

    fun addFeedback(studentId: String, feedbackText: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STUDENT_ID, studentId)
            put(COLUMN_FEEDBACK_TEXT, feedbackText)
        }
        db.insert(TABLE_FEEDBACK, null, values)
        db.close()
    }
    
    fun logPageUsage(pageName: String, durationSeconds: Long) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PAGE_NAME, pageName)
            put(COLUMN_DURATION, durationSeconds)
        }
        db.insert(TABLE_USAGE, null, values)
        db.close()
    }
    
    fun getPageUsages(): Map<String, Long> {
        val usages = mutableMapOf<String, Long>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_PAGE_NAME, SUM($COLUMN_DURATION) FROM $TABLE_USAGE GROUP BY $COLUMN_PAGE_NAME", null)
        if (cursor.moveToFirst()) {
            do {
                val pageName = cursor.getString(0)
                val duration = cursor.getLong(1)
                usages[pageName] = duration
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return usages
    }
}