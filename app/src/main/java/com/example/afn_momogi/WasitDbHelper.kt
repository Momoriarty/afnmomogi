package com.example.afn_momogi

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class WasitNote(
    val id: Long,
    val title: String,
    val desc: String
)

class WasitDbHelper(context: Context) : SQLiteOpenHelper(context, "gms_wasit.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE wasit_notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT)"
        )
        // Seed data awal biar langsung terlihat saat dibuka
        db.execSQL("INSERT INTO wasit_notes (title, description) VALUES ('Kartu Kuning #7 Vamos Riau', 'Menit 18 • Pelanggaran keras di area penalti')")
        db.execSQL("INSERT INTO wasit_notes (title, description) VALUES ('Pergantian Kiper Garuda Muda', 'Menit 24 • Rotasi kiper babak kedua')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS wasit_notes")
        onCreate(db)
    }

    fun getAllNotes(): MutableList<WasitNote> {
        val list = mutableListOf<WasitNote>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, title, description FROM wasit_notes ORDER BY id DESC", null)
        while (cursor.moveToNext()) {
            list.add(WasitNote(cursor.getLong(0), cursor.getString(1), cursor.getString(2)))
        }
        cursor.close()
        return list
    }

    fun insertNote(title: String, desc: String) {
        val cv = ContentValues().apply {
            put("title", title)
            put("description", desc)
        }
        writableDatabase.insert("wasit_notes", null, cv)
    }

    fun deleteNote(id: Long) {
        writableDatabase.delete("wasit_notes", "id = ?", arrayOf(id.toString()))
    }
}