package com.example.tiendavirtual_app.categoria.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Modelo de datos simple para Categoria
data class DCategoria(
    val id: Long = 0,
    val nombre: String
)

class CategoriaDBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    
    companion object {
        private const val DATABASE_NAME = "categorias.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_CATEGORIAS = "categorias"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NOMBRE = "nombre"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_CATEGORIAS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIAS")
        onCreate(db)
    }

    fun getLista(): List<DCategoria> {
        val categorias = mutableListOf<DCategoria>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CATEGORIAS ORDER BY $COLUMN_ID", null)
        
        if (cursor.moveToFirst()) {
            do {
                val categoria = DCategoria(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE))
                )
                categorias.add(categoria)
            } while (cursor.moveToNext())
        }
        
        cursor.close()
        db.close()
        return categorias
    }

    fun agregar(nombre: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, nombre)
        }
        
        val resultado = db.insert(TABLE_CATEGORIAS, null, values)
        db.close()
        return resultado
    }

    fun actualizar(id: Long, nombre: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, nombre)
        }
        
        val resultado = db.update(TABLE_CATEGORIAS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return resultado > 0
    }

    fun eliminar(id: Long): Boolean {
        val db = writableDatabase
        val resultado = db.delete(TABLE_CATEGORIAS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return resultado > 0
    }

    fun existe(id: Long): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CATEGORIAS WHERE $COLUMN_ID = ?", arrayOf(id.toString()))
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        db.close()
        return count > 0
    }
}