package com.example.tiendavirtual_app.pedido.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Modelo simple para Detalle de Pedido
data class DDetallePedido(
    val idPedido: Int,
    val idProducto: Long,
    val cantidad: Int,
    val subtotal: Double
)

// Helper KISS: usa misma base "pedidos.db" y garantiza tabla con CREATE IF NOT EXISTS en cada operación
class DetallePedidoDBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        internal const val DATABASE_NAME = "pedidos.db"
        internal const val DATABASE_VERSION = 2  // Sincronizado con PedidoDBHelper

        internal const val TABLE_DETALLE = "detalle_pedido"
        internal const val COL_ID_PEDIDO = "id_pedido"
        internal const val COL_ID_PRODUCTO = "id_producto"
        internal const val COL_CANTIDAD = "cantidad"
        internal const val COL_SUBTOTAL = "subtotal"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // No asumimos orden de creación; igualmente creamos con IF NOT EXISTS
        ensureTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Asegurar que la tabla existe independientemente de la versión
        ensureTable(db)
    }

    private fun ensureTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_DETALLE (
                $COL_ID_PEDIDO INTEGER,
                $COL_ID_PRODUCTO INTEGER,
                $COL_CANTIDAD INTEGER NOT NULL,
                $COL_SUBTOTAL REAL NOT NULL,
                PRIMARY KEY($COL_ID_PEDIDO,$COL_ID_PRODUCTO)
            )
            """.trimIndent()
        )
    }

    fun obtenerPorPedido(idPedido: Int): List<DDetallePedido> {
        val db = readableDatabase
        ensureTable(db)
        val lista = mutableListOf<DDetallePedido>()
        val c = db.query(TABLE_DETALLE, null, "$COL_ID_PEDIDO = ?", arrayOf(idPedido.toString()), null, null, null)
        while (c.moveToNext()) {
            lista += DDetallePedido(
                idPedido = c.getInt(c.getColumnIndexOrThrow(COL_ID_PEDIDO)),
                idProducto = c.getLong(c.getColumnIndexOrThrow(COL_ID_PRODUCTO)),
                cantidad = c.getInt(c.getColumnIndexOrThrow(COL_CANTIDAD)),
                subtotal = c.getDouble(c.getColumnIndexOrThrow(COL_SUBTOTAL))
            )
        }
        c.close()
        db.close()
        return lista
    }

    fun agregarOActualizar(detalle: DDetallePedido): Boolean {
        val db = writableDatabase
        ensureTable(db)

        // Si ya existe la línea (pedido+producto), actualizamos; si no, insertamos
        val values = ContentValues().apply {
            put(COL_ID_PEDIDO, detalle.idPedido)
            put(COL_ID_PRODUCTO, detalle.idProducto)
            put(COL_CANTIDAD, detalle.cantidad)
            put(COL_SUBTOTAL, detalle.subtotal)
        }

        val updated = db.update(
            TABLE_DETALLE,
            values,
            "$COL_ID_PEDIDO = ? AND $COL_ID_PRODUCTO = ?",
            arrayOf(detalle.idPedido.toString(), detalle.idProducto.toString())
        )

        val ok = if (updated > 0) updated > 0 else db.insert(TABLE_DETALLE, null, values) > 0
        db.close()
        return ok
    }

    fun actualizar(detalle: DDetallePedido): Boolean {
        val db = writableDatabase
        ensureTable(db)
        val values = ContentValues().apply {
            put(COL_CANTIDAD, detalle.cantidad)
            put(COL_SUBTOTAL, detalle.subtotal)
        }
        val res = db.update(
            TABLE_DETALLE,
            values,
            "$COL_ID_PEDIDO = ? AND $COL_ID_PRODUCTO = ?",
            arrayOf(detalle.idPedido.toString(), detalle.idProducto.toString())
        )
        db.close()
        return res > 0
    }

    fun eliminarLinea(idPedido: Int, idProducto: Long): Boolean {
        val db = writableDatabase
        ensureTable(db)
        val res = db.delete(
            TABLE_DETALLE,
            "$COL_ID_PEDIDO = ? AND $COL_ID_PRODUCTO = ?",
            arrayOf(idPedido.toString(), idProducto.toString())
        )
        db.close()
        return res > 0
    }

    fun eliminarPorPedido(idPedido: Int): Int {
        val db = writableDatabase
        ensureTable(db)
        val res = db.delete(TABLE_DETALLE, "$COL_ID_PEDIDO = ?", arrayOf(idPedido.toString()))
        db.close()
        return res
    }

    fun calcularTotal(idPedido: Int): Double {
        val db = readableDatabase
        ensureTable(db)
        var total = 0.0
        val c = db.rawQuery(
            "SELECT SUM($COL_SUBTOTAL) as total FROM $TABLE_DETALLE WHERE $COL_ID_PEDIDO = ?",
            arrayOf(idPedido.toString())
        )
        if (c.moveToFirst()) {
            total = c.getDouble(0)
        }
        c.close()
        db.close()
        return total
    }

    // Método para verificar si un producto está asociado a pedidos activos
    fun tieneProductoEnPedidosActivos(idProducto: Long): Boolean {
        val db = readableDatabase
        ensureTable(db)
        
        // Consulta que verifica si el producto está en detalles de pedidos con estado "Pendiente" o "En proceso"
        val cursor = db.rawQuery("""
            SELECT COUNT(*) FROM $TABLE_DETALLE d
            INNER JOIN pedidos p ON d.$COL_ID_PEDIDO = p.idPedido
            WHERE d.$COL_ID_PRODUCTO = ? AND p.estado IN ('Pendiente', 'En proceso')
        """.trimIndent(), arrayOf(idProducto.toString()))
        
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        
        cursor.close()
        db.close()
        
        return count > 0
    }

    // Método para obtener información de pedidos que contienen un producto
    fun obtenerPedidosConProducto(idProducto: Long): List<String> {
        val db = readableDatabase
        ensureTable(db)
        val pedidos = mutableListOf<String>()
        
        val cursor = db.rawQuery("""
            SELECT p.idPedido, p.estado, p.fechaPedido FROM $TABLE_DETALLE d
            INNER JOIN pedidos p ON d.$COL_ID_PEDIDO = p.idPedido
            WHERE d.$COL_ID_PRODUCTO = ? AND p.estado IN ('Pendiente', 'En proceso')
        """.trimIndent(), arrayOf(idProducto.toString()))
        
        while (cursor.moveToNext()) {
            val idPedido = cursor.getInt(0)
            val estado = cursor.getString(1)
            val fecha = cursor.getString(2)
            pedidos.add("Pedido #$idPedido ($estado) - $fecha")
        }
        
        cursor.close()
        db.close()
        
        return pedidos
    }
}