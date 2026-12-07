package com.example.finaltext.data

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.sqlite.SQLiteQueryBuilder
import android.net.Uri

class AppDataContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.finaltext.provider"
        val CONTENT_URI_FOCUS = Uri.parse("content://$AUTHORITY/focus")
        val CONTENT_URI_USAGE = Uri.parse("content://$AUTHORITY/usage")

        private const val FOCUS = 1
        private const val USAGE = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "focus", FOCUS)
            addURI(AUTHORITY, "usage", USAGE)
        }
    }

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(): Boolean {
        dbHelper = DatabaseHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val queryBuilder = SQLiteQueryBuilder()
        when (uriMatcher.match(uri)) {
            FOCUS -> queryBuilder.tables = DatabaseHelper.TABLE_FOCUS
            USAGE -> queryBuilder.tables = DatabaseHelper.TABLE_USAGE
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        val db = dbHelper.readableDatabase
        val cursor = queryBuilder.query(db, projection, selection, selectionArgs, null, null, sortOrder)
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            FOCUS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.focus"
            USAGE -> "vnd.android.cursor.dir/vnd.$AUTHORITY.usage"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        throw UnsupportedOperationException("Insert not supported")
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        throw UnsupportedOperationException("Delete not supported")
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        throw UnsupportedOperationException("Update not supported")
    }
}