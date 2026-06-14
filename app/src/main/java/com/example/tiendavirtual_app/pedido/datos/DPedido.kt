package com.example.tiendavirtual_app.pedido.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Modelo de datos para Pedido
data class DPedido(
    val idPedido: Int = 0,
    val idUsuario: Int,
    val fechaPedido: String,
    val estado: String,
    val total: Double,
    val direccionEntrega: String,
    val tipoEntrega: String = "En tienda"
)


class PedidoDBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    
    companion object {
    // Usamos el mismo archivo de base de datos que detalle para mantener todo junto
    private const val DATABASE_NAME = "pedidos.db"
        private const val DATABASE_VERSION = 2  // Incrementamos versión para agregar nueva columna
        private const val TABLE_PEDIDOS = "pedidos"
        
        // Columnas de la tabla
        private const val COLUMN_ID = "id_pedido"
        private const val COLUMN_ID_USUARIO = "id_usuario"
        private const val COLUMN_FECHA = "fecha_pedido"
        private const val COLUMN_ESTADO = "estado"
        private const val COLUMN_TOTAL = "total"
        private const val COLUMN_DIRECCION = "direccion_entrega"
        private const val COLUMN_TIPO_ENTREGA = "tipo_entrega"
    }

    override fun onCreate(db: SQLiteDatabase) {
        ensureTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Agregar columna tipo_entrega a tablas existentes
            db.execSQL("ALTER TABLE $TABLE_PEDIDOS ADD COLUMN $COLUMN_TIPO_ENTREGA TEXT DEFAULT 'En tienda'")
        }
    }

    // Garantiza la existencia de la tabla incluso si la BD fue creada por otro helper primero
    private fun ensureTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PEDIDOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ID_USUARIO INTEGER NOT NULL,
                $COLUMN_FECHA TEXT NOT NULL,
                $COLUMN_ESTADO TEXT NOT NULL,
                $COLUMN_TOTAL REAL NOT NULL,
                $COLUMN_DIRECCION TEXT NOT NULL,
                $COLUMN_TIPO_ENTREGA TEXT DEFAULT 'En tienda'
            )
            """.trimIndent()
        )
    }

    
    fun insertar(pedido: DPedido): Long {
        val db = writableDatabase
        ensureTable(db)
        val values = ContentValues().apply {
            put(COLUMN_ID_USUARIO, pedido.idUsuario)
            put(COLUMN_FECHA, pedido.fechaPedido)
            put(COLUMN_ESTADO, pedido.estado)
            put(COLUMN_TOTAL, pedido.total)
            put(COLUMN_DIRECCION, pedido.direccionEntrega)
            put(COLUMN_TIPO_ENTREGA, pedido.tipoEntrega)
        }
        
        val resultado = db.insert(TABLE_PEDIDOS, null, values)
        db.close()
        return resultado
    }

    fun obtenerTodos(): List<DPedido> {
        val pedidos = mutableListOf<DPedido>()
        val db = readableDatabase
        ensureTable(db)
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PEDIDOS ORDER BY $COLUMN_ID DESC", null)
        
        if (cursor.moveToFirst()) {
            do {
                val pedido = DPedido(
                    idPedido = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    idUsuario = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_USUARIO)),
                    fechaPedido = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    estado = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ESTADO)),
                    total = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL)),
                    direccionEntrega = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIRECCION)),
                    tipoEntrega = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIPO_ENTREGA)) ?: "En tienda"
                )
                pedidos.add(pedido)
            } while (cursor.moveToNext())
        }
        
        cursor.close()
        db.close()
        return pedidos
    }

    fun actualizar(pedido: DPedido): Int {
        val db = writableDatabase
        ensureTable(db)
        val values = ContentValues().apply {
            put(COLUMN_ID_USUARIO, pedido.idUsuario)
            put(COLUMN_FECHA, pedido.fechaPedido)
            put(COLUMN_ESTADO, pedido.estado)
            put(COLUMN_TOTAL, pedido.total)
            put(COLUMN_DIRECCION, pedido.direccionEntrega)
            put(COLUMN_TIPO_ENTREGA, pedido.tipoEntrega)
        }
        
        val resultado = db.update(TABLE_PEDIDOS, values, "$COLUMN_ID = ?", arrayOf(pedido.idPedido.toString()))
        db.close()
        return resultado
    }

    fun actualizarTotal(idPedido: Int, total: Double): Int {
        val db = writableDatabase
        ensureTable(db)
        val values = ContentValues().apply {
            put(COLUMN_TOTAL, total)
        }
        val res = db.update(TABLE_PEDIDOS, values, "$COLUMN_ID = ?", arrayOf(idPedido.toString()))
        db.close()
        return res
    }

    fun eliminar(idPedido: Int): Int {
        val db = writableDatabase
        ensureTable(db)
        val resultado = db.delete(TABLE_PEDIDOS, "$COLUMN_ID = ?", arrayOf(idPedido.toString()))
        db.close()
        return resultado
    }
}