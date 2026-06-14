package com.example.tiendavirtual_app.pedido.negocio

import android.content.Context
import com.example.tiendavirtual_app.pedido.datos.DDetallePedido
import com.example.tiendavirtual_app.pedido.datos.DetallePedidoDBHelper
import com.example.tiendavirtual_app.pedido.datos.PedidoDBHelper

/**
 * Capa de negocio para Detalle de Pedido
 * Maneja las líneas de productos de un pedido
 */
class NDetallePedido(private val context: Context) {
    
    private val detalleHelper = DetallePedidoDBHelper(context)
    private val pedidoHelper = PedidoDBHelper(context)
    
    /**
     * Obtener todas las líneas de detalle de un pedido
     */
    fun listarPorPedido(idPedido: String): List<DDetallePedido> {
        val id = idPedido.toIntOrNull() ?: return emptyList()
        if (id <= 0) return emptyList()
        return detalleHelper.obtenerPorPedido(id)
    }
    
    /**
     * Agregar o actualizar una línea de detalle
     * Si la combinación (pedido, producto) ya existe, actualiza la cantidad/subtotal
     */
    fun agregarOActualizar(idPedido: String, idProducto: String, cantidad: String, subtotal: String): Boolean {
        val pid = idPedido.toIntOrNull() ?: return false
        val prodId = idProducto.toLongOrNull() ?: return false
        val qty = cantidad.toIntOrNull() ?: return false
        val sub = subtotal.toDoubleOrNull() ?: return false
        
        if (pid <= 0 || prodId <= 0 || qty <= 0 || sub < 0) return false
        
        val detalle = DDetallePedido(pid, prodId, qty, sub)
        val resultado = detalleHelper.agregarOActualizar(detalle)
        
        // Sincronizar total del pedido después de la operación
        if (resultado) {
            sincronizarTotal(idPedido)
        }
        
        return resultado
    }
    
    /**
     * Eliminar una línea específica de detalle
     */
    fun eliminarLinea(idPedido: String, idProducto: String): Boolean {
        val pid = idPedido.toIntOrNull() ?: return false
        val prodId = idProducto.toLongOrNull() ?: return false
        
        if (pid <= 0 || prodId <= 0) return false
        
        val resultado = detalleHelper.eliminarLinea(pid, prodId)
        
        // Sincronizar total del pedido después de la operación
        if (resultado) {
            sincronizarTotal(idPedido)
        }
        
        return resultado
    }
    
    /**
     * Eliminar todas las líneas de detalle de un pedido
     */
    fun eliminarTodoPorPedido(idPedido: String): Int {
        val pid = idPedido.toIntOrNull() ?: return 0
        if (pid <= 0) return 0
        
        val resultado = detalleHelper.eliminarPorPedido(pid)
        
        // Sincronizar total del pedido (quedará en 0)
        if (resultado > 0) {
            sincronizarTotal(idPedido)
        }
        
        return resultado
    }
    
    /**
     * Calcular el total de un pedido desde su detalle
     */
    fun calcularTotalDesdeDetalle(idPedido: String): Double {
        val pid = idPedido.toIntOrNull() ?: return 0.0
        if (pid <= 0) return 0.0
        return detalleHelper.calcularTotal(pid)
    }
    
    /**
     * Sincronizar el total del pedido con el total calculado desde el detalle
     */
    fun sincronizarTotal(idPedido: String): Boolean {
        val pid = idPedido.toIntOrNull() ?: return false
        if (pid <= 0) return false
        
        val total = detalleHelper.calcularTotal(pid)
        return pedidoHelper.actualizarTotal(pid, total) > 0
    }
}