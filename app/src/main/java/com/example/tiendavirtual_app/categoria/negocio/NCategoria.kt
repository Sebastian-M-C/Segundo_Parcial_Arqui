package com.example.tiendavirtual_app.categoria.negocio

import android.content.Context
import com.example.tiendavirtual_app.categoria.datos.DCategoria
import com.example.tiendavirtual_app.categoria.datos.CategoriaDBHelper

class NCategoria(private val context: Context) {
    private val dbHelper = CategoriaDBHelper(context)

    fun getLista(): List<DCategoria> {
        return dbHelper.getLista()
    }

    fun agregar(nombre: String): Long {
        if (nombre.trim().isEmpty()) {
            return -1L
        }
        return dbHelper.agregar(nombre.trim())
    }

    fun actualizar(id: Long, nombre: String): Boolean {
        if (nombre.trim().isEmpty()) {
            return false
        }
        return dbHelper.actualizar(id, nombre.trim())
    }

    fun eliminar(id: Long): Boolean {
        // Verificar si la categoría tiene productos asociados
        val nProducto = com.example.tiendavirtual_app.producto.negocio.NProducto(context)
        if (nProducto.tieneProductosEnCategoria(id)) {
            return false // No se puede eliminar
        }
        
        return dbHelper.eliminar(id)
    }

    // Método para verificar si una categoría tiene productos asociados
    fun tieneProductosAsociados(id: Long): Boolean {
        val nProducto = com.example.tiendavirtual_app.producto.negocio.NProducto(context)
        return nProducto.tieneProductosEnCategoria(id)
    }

    fun existe(id: Long): Boolean {
        return dbHelper.existe(id)
    }
}
