package com.example.tiendavirtual_app.producto.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class DProducto(
    val idProducto: Long = 0,
    val nombre: String,
    val descripcion: String,
    val precio: String,
    val stock: String,
    val idCategoria: Long
) {
    class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "ecommerce.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS producto (
                    idProducto INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    descripcion TEXT,
                    precio TEXT NOT NULL,
                    stock TEXT NOT NULL,
                    idCategoria INTEGER NOT NULL
                )
            """)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS producto")
            onCreate(db)
        }
    }

    companion object {
        fun getLista(): List<DProducto> {
            // Esta función no debe usarse - usar getLista(context) en su lugar
            return emptyList()
        }

        fun agregar(context: Context, nombre: String, descripcion: String, precio: String, stock: String, idCategoria: Long): Long {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.writableDatabase

            val values = ContentValues().apply {
                put("nombre", nombre)
                put("descripcion", descripcion)
                put("precio", precio)
                put("stock", stock)
                put("idCategoria", idCategoria)
            }

            val resultado = db.insert("producto", null, values)
            db.close()
            return resultado
        }

        fun actualizar(context: Context, id: Long, nombre: String, descripcion: String, precio: String, stock: String, idCategoria: Long): Boolean {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.writableDatabase

            val values = ContentValues().apply {
                put("nombre", nombre)
                put("descripcion", descripcion)
                put("precio", precio)
                put("stock", stock)
                put("idCategoria", idCategoria)
            }

            val resultado = db.update("producto", values, "idProducto = ?", arrayOf(id.toString()))
            db.close()
            return resultado > 0
        }

        fun eliminar(context: Context, id: Long): Boolean {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.writableDatabase
            val resultado = db.delete("producto", "idProducto = ?", arrayOf(id.toString()))
            db.close()
            return resultado > 0
        }

        // Método para verificar si una categoría tiene productos asociados
        fun tieneProductosEnCategoria(context: Context, idCategoria: Long): Boolean {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase

            val cursor = db.rawQuery(
                "SELECT COUNT(*) FROM producto WHERE idCategoria = ?",
                arrayOf(idCategoria.toString())
            )

            var count = 0
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0)
            }

            cursor.close()
            db.close()

            return count > 0
        }

        // Método para descontar stock de un producto
        fun descontarStock(context: Context, idProducto: Long, cantidad: Int): Boolean {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.writableDatabase

            // Primero obtener el stock actual
            val cursor = db.query(
                "producto",
                arrayOf("stock"),
                "idProducto = ?",
                arrayOf(idProducto.toString()),
                null, null, null
            )

            var stockActual = 0
            if (cursor.moveToFirst()) {
                stockActual = cursor.getString(0).toIntOrNull() ?: 0
            }
            cursor.close()

            // Verificar si hay stock suficiente
            if (stockActual < cantidad) {
                db.close()
                return false
            }

            // Descontar el stock
            val nuevoStock = stockActual - cantidad
            val values = ContentValues().apply {
                put("stock", nuevoStock.toString())
            }

            val resultado = db.update(
                "producto",
                values,
                "idProducto = ?",
                arrayOf(idProducto.toString())
            )

            db.close()
            return resultado > 0
        }

        // Método para verificar stock disponible
        fun obtenerStock(context: Context, idProducto: Long): Int {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase

            val cursor = db.query(
                "producto",
                arrayOf("stock"),
                "idProducto = ?",
                arrayOf(idProducto.toString()),
                null, null, null
            )

            var stock = 0
            if (cursor.moveToFirst()) {
                stock = cursor.getString(0).toIntOrNull() ?: 0
            }

            cursor.close()
            db.close()

            return stock
        }

        fun getLista(context: Context): List<DProducto> {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase
            val productos = mutableListOf<DProducto>()

            val cursor = db.query("producto", null, null, null, null, null, null)

            while (cursor.moveToNext()) {
                val producto = DProducto(
                    idProducto = cursor.getLong(cursor.getColumnIndexOrThrow("idProducto")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    precio = cursor.getString(cursor.getColumnIndexOrThrow("precio")),
                    stock = cursor.getString(cursor.getColumnIndexOrThrow("stock")),
                    idCategoria = cursor.getLong(cursor.getColumnIndexOrThrow("idCategoria"))
                )
                productos.add(producto)
            }

            cursor.close()
            db.close()
            return productos
        }

        fun existe(context: Context, id: Long): Boolean {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                "producto",
                arrayOf("idProducto"),
                "idProducto = ?",
                arrayOf(id.toString()),
                null,
                null,
                null
            )
            val exists = cursor.moveToFirst()
            cursor.close()
            db.close()
            return exists
        }
    }
}