package ir.jaamebaade.jaamebaade_client.utility

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import ir.jaamebaade.jaamebaade_client.database.AppDatabase
import java.io.Reader
import java.io.Writer
import javax.inject.Inject

/** Portable, versioned database snapshot. FTS is derived and rebuilt by Room's triggers. */
class DatabaseBackup @Inject constructor(private val database: AppDatabase) {
    private val tables = listOf(
        "poets", "categories", "poems", "verses", "labels", "bookmarks", "highlights",
        "comments", "history", "search_history", "bookmark_label_cross_refs", "highlight_label_cross_refs",
    )

    fun export(writer: Writer) {
        database.runInTransaction(Runnable {
            val db = database.openHelper.writableDatabase
            db.query("SELECT 1 FROM poets WHERE download_status = 'Downloading' LIMIT 1").use { check(!it.moveToFirst()) }
            JsonWriter(writer).apply {
                beginObject()
                name("format").value("jaamesokhan-android")
                name("version").value(db.version.toLong())
                tables.forEach { table ->
                    name(table).beginArray()
                    db.query("SELECT * FROM `$table`").use { cursor ->
                        while (cursor.moveToNext()) {
                            beginObject()
                            cursor.columnNames.forEachIndexed { index, column ->
                                name(column)
                                when (cursor.getType(index)) {
                                    Cursor.FIELD_TYPE_NULL -> nullValue()
                                    Cursor.FIELD_TYPE_INTEGER -> value(cursor.getLong(index))
                                    Cursor.FIELD_TYPE_FLOAT -> value(cursor.getDouble(index))
                                    Cursor.FIELD_TYPE_STRING -> value(cursor.getString(index))
                                    else -> error("Unsupported column type")
                                }
                            }
                            endObject()
                        }
                    }
                    endArray()
                }
                endObject()
                flush()
            }
        })
    }

    /** Replace all data in one transaction. Invalid/truncated backups roll back completely. */
    fun restore(reader: Reader) {
        database.runInTransaction(Runnable {
            val db = database.openHelper.writableDatabase
            JsonReader(reader).apply {
                beginObject()
                require(nextName() == "format" && nextString() == "jaamesokhan-android")
                require(nextName() == "version" && nextInt() == db.version) {
                    "Backup database version does not match"
                }
                val columns = tables.associateWith { table ->
                    db.query("SELECT * FROM `$table` LIMIT 0").use { it.columnNames.toSet() }
                }
                tables.asReversed().forEach { db.execSQL("DELETE FROM `$it`") }
                tables.forEach { table ->
                    require(nextName() == table)
                    beginArray()
                    while (hasNext()) {
                        val row = ContentValues()
                        beginObject()
                        while (hasNext()) {
                            val column = nextName()
                            require(column in columns.getValue(table) && !row.containsKey(column))
                            when (peek()) {
                                JsonToken.NULL -> { nextNull(); row.putNull(column) }
                                JsonToken.STRING -> row.put(column, nextString())
                                JsonToken.NUMBER -> row.put(column, nextLong())
                                else -> error("Invalid backup value")
                            }
                        }
                        endObject()
                        require(row.keySet() == columns.getValue(table))
                        check(db.insert(table, SQLiteDatabase.CONFLICT_ABORT, row) != -1L)
                    }
                    endArray()
                }
                endObject()
                require(peek() == JsonToken.END_DOCUMENT)
                db.query("SELECT 1 FROM poets WHERE download_status = 'Downloading' LIMIT 1").use { check(!it.moveToFirst()) }
                db.query("PRAGMA foreign_key_check").use { check(!it.moveToFirst()) }
            }
        })
    }
}
