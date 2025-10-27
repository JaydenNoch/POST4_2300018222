package com.zaidan222.post4

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "warganegara.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "tb_warga"
        const val COL_ID = "id"
        const val COL_NAMA = "nama"
        const val COL_NIK = "nik"
        const val COL_ALAMAT = "alamat"
        const val COL_JK = "jenis_kelamin"
        const val COL_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT,
                $COL_NIK TEXT,
                $COL_ALAMAT TEXT,
                $COL_JK TEXT,
                $COL_STATUS TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
