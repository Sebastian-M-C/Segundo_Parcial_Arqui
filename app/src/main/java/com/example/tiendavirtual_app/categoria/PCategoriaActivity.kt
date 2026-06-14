package com.example.tiendavirtual_app.categoria

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavirtual_app.R
import com.example.tiendavirtual_app.categoria.negocio.NCategoria
import com.example.tiendavirtual_app.categoria.datos.DCategoria

class PCategoriaActivity : AppCompatActivity() {
    private lateinit var nCategoria: NCategoria
    private lateinit var txtNombre: EditText
    private lateinit var lst: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private var categoriaSeleccionada: DCategoria? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pcategoria_simple)

        nCategoria = NCategoria(this)
        txtNombre = findViewById(R.id.txtNombre)
        lst = findViewById(R.id.lstCategorias)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        lst.adapter = adapter

        findViewById<Button>(R.id.btnAgregar).setOnClickListener { agregar() }
        findViewById<Button>(R.id.btnActualizar).setOnClickListener { actualizar() }
        findViewById<Button>(R.id.btnEliminar).setOnClickListener { eliminar() }

        lst.setOnItemClickListener { _, _, position, _ ->
            val categorias = nCategoria.getLista()
            if (position < categorias.size) {
                categoriaSeleccionada = categorias[position]
                txtNombre.setText(categoriaSeleccionada?.nombre ?: "")
                mostrarMensaje("Categoría seleccionada: ${categoriaSeleccionada?.nombre}")
            }
        }

        listar()
    }

    private fun listar() {
        val datos = nCategoria.getLista()
        adapter.clear()
        adapter.addAll(datos.map { "${it.id} - ${it.nombre}" })
        adapter.notifyDataSetChanged()
    }

    private fun agregar() {
        val nombre = txtNombre.text.toString().trim()

        if (nombre.isEmpty()) {
            mostrarMensaje("El nombre es obligatorio")
            return
        }

        val nuevoId = nCategoria.agregar(nombre)
        if (nuevoId > 0) {
            mostrarMensaje("Categoría agregada correctamente (ID: $nuevoId)")
            limpiarCampos()
            listar()
        } else {
            mostrarMensaje("Error al agregar categoría")
        }
    }

    private fun actualizar() {
        val nombre = txtNombre.text.toString().trim()

        if (nombre.isEmpty()) {
            mostrarMensaje("El nombre es obligatorio")
            return
        }

        if (categoriaSeleccionada == null) {
            mostrarMensaje("Seleccione una categoría de la lista para actualizar")
            return
        }

        val resultado = nCategoria.actualizar(categoriaSeleccionada!!.id, nombre)
        mostrarMensaje(if (resultado) "Categoría actualizada correctamente" else "Error al actualizar categoría")
        if (resultado) {
            limpiarCampos()
            listar()
        }
    }

    private fun eliminar() {
        if (categoriaSeleccionada == null) {
            mostrarMensaje("Seleccione una categoría de la lista para eliminar")
            return
        }

        // Verificar si la categoría tiene productos asociados
        if (nCategoria.tieneProductosAsociados(categoriaSeleccionada!!.id)) {
            mostrarMensaje("⚠️ No se puede eliminar la categoría '${categoriaSeleccionada!!.nombre}' porque tiene productos asociados. Elimine primero los productos de esta categoría.")
            return
        }

        val resultado = nCategoria.eliminar(categoriaSeleccionada!!.id)
        mostrarMensaje(if (resultado) "Categoría eliminada correctamente" else "Error al eliminar categoría")
        if (resultado) {
            limpiarCampos()
            listar()
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun limpiarCampos() {
        txtNombre.text.clear()
        categoriaSeleccionada = null
    }
}
