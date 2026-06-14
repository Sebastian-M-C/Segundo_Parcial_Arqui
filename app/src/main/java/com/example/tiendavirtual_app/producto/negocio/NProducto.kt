// NProductoConStrategy.kt
package com.example.tiendavirtual_app.producto.negocio

import android.content.Context
import com.example.tiendavirtual_app.producto.datos.DProducto

// ============================================
// INTERFACE ESTRATEGIA (Strategy Interface)
// ============================================
interface EstrategiaValidacionProducto {
    fun validar(nombre: String, precio: String, stock: String): Boolean
    fun obtenerMensajeError(): String
}

// ============================================
// ESTRATEGIAS CONCRETAS (Concrete Strategies) - HERENCIA
// ============================================

class EstrategiaValidacionBasica : EstrategiaValidacionProducto {
    override fun validar(nombre: String, precio: String, stock: String): Boolean {
        return nombre.trim().isNotEmpty() &&
                precio.trim().isNotEmpty() &&
                stock.trim().isNotEmpty()
    }

    override fun obtenerMensajeError(): String {
        return "❌ Nombre, precio y stock son obligatorios"
    }
}

class EstrategiaValidacionAvanzada : EstrategiaValidacionProducto {
    override fun validar(nombre: String, precio: String, stock: String): Boolean {
        if (nombre.trim().isEmpty() || precio.trim().isEmpty() || stock.trim().isEmpty()) {
            return false
        }

        val precioValido = precio.toDoubleOrNull() != null && precio.toDouble() > 0
        val stockValido = stock.toIntOrNull() != null && stock.toInt() >= 0
        val nombreValido = nombre.length >= 3

        return precioValido && stockValido && nombreValido
    }

    override fun obtenerMensajeError(): String {
        return "❌ Verifique: precio>0, stock>=0, nombre>=3 caracteres"
    }
}

class EstrategiaValidacionPermisiva : EstrategiaValidacionProducto {
    override fun validar(nombre: String, precio: String, stock: String): Boolean {
        return nombre.trim().isNotEmpty()
    }

    override fun obtenerMensajeError(): String {
        return "❌ El nombre es obligatorio"
    }
}

// ============================================
// CONTEXTO (Context) - AGREGACIÓN con Interface
// ============================================
class NProducto(private val context: Context) {

    // ✅ AGREGACIÓN: Contexto TIENE-UNA estrategia
    private var estrategiaValidacion: EstrategiaValidacionProducto = EstrategiaValidacionAvanzada()

    // Método para CLIENTE cambiar estrategia
    fun cambiarEstrategia(nuevaEstrategia: EstrategiaValidacionProducto) {
        this.estrategiaValidacion = nuevaEstrategia
    }

    fun obtenerEstrategiaActual(): String {
        return estrategiaValidacion::class.simpleName ?: "Desconocida"
    }

    // Métodos de conveniencia para CLIENTE
    fun usarValidacionBasica() = cambiarEstrategia(EstrategiaValidacionBasica())
    fun usarValidacionAvanzada() = cambiarEstrategia(EstrategiaValidacionAvanzada())
    fun usarValidacionPermisiva() = cambiarEstrategia(EstrategiaValidacionPermisiva())

    // ========== MÉTODOS QUE USAN STRATEGY ==========

    fun agregar(nombre: String, descripcion: String, precio: String, stock: String, idCategoria: Long): String {
        // ✅ DELEGACIÓN a la estrategia
        if (!estrategiaValidacion.validar(nombre, precio, stock)) {
            return "${estrategiaValidacion.obtenerMensajeError()} | Estrategia: ${obtenerEstrategiaActual()}"
        }

        val resultado = DProducto.agregar(context, nombre.trim(), descripcion.trim(), precio.trim(), stock.trim(), idCategoria)

        return if (resultado > 0) {
            "✅ Producto agregado (ID: $resultado) | Estrategia: ${obtenerEstrategiaActual()}"
        } else {
            "❌ Error al guardar"
        }
    }

    fun actualizar(idProducto: Long, nombre: String, descripcion: String, precio: String, stock: String, idCategoria: Long): String {
        // ✅ DELEGACIÓN a la estrategia
        if (!estrategiaValidacion.validar(nombre, precio, stock)) {
            return "${estrategiaValidacion.obtenerMensajeError()} | Estrategia: ${obtenerEstrategiaActual()}"
        }

        val resultado = DProducto.actualizar(context, idProducto, nombre.trim(), descripcion.trim(), precio.trim(), stock.trim(), idCategoria)

        return if (resultado) {
            "✅ Producto actualizado | Estrategia: ${obtenerEstrategiaActual()}"
        } else {
            "❌ Error al actualizar"
        }
    }

    // ========== MÉTODOS SIN STRATEGY ==========
    fun getLista(): List<DProducto> = DProducto.getLista(context)
    fun obtenerProductos(): List<DProducto> = DProducto.getLista(context)

    fun eliminar(idProducto: Long): Boolean {
        if (tieneProductoEnPedidosActivos(idProducto)) {
            return false
        }
        return DProducto.eliminar(context, idProducto)
    }

    fun tieneProductosEnCategoria(idCategoria: Long): Boolean {
        return DProducto.tieneProductosEnCategoria(context, idCategoria)
    }

    fun verificarStock(idProducto: Long, cantidadRequerida: Int): Boolean {
        val stockDisponible = DProducto.obtenerStock(context, idProducto)
        return stockDisponible >= cantidadRequerida
    }

    fun obtenerStock(idProducto: Long): Int {
        return DProducto.obtenerStock(context, idProducto)
    }

    fun descontarStock(idProducto: Long, cantidad: Int): Boolean {
        return DProducto.descontarStock(context, idProducto, cantidad)
    }

    fun tieneProductoEnPedidosActivos(idProducto: Long): Boolean {
        val detalleHelper = com.example.tiendavirtual_app.pedido.datos.DetallePedidoDBHelper(context)
        return detalleHelper.tieneProductoEnPedidosActivos(idProducto)
    }

    fun obtenerPedidosConProducto(idProducto: Long): List<String> {
        val detalleHelper = com.example.tiendavirtual_app.pedido.datos.DetallePedidoDBHelper(context)
        return detalleHelper.obtenerPedidosConProducto(idProducto)
    }
}