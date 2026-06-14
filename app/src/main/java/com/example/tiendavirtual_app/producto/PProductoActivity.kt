// PProductoActivity.kt - CLIENTE COMPLETO
package com.example.tiendavirtual_app.producto

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavirtual_app.R
import com.example.tiendavirtual_app.producto.negocio.NProducto
import com.example.tiendavirtual_app.producto.datos.DProducto
import com.example.tiendavirtual_app.categoria.negocio.NCategoria
import com.example.tiendavirtual_app.categoria.datos.DCategoria

class PProductoActivity : AppCompatActivity() {

    private lateinit var txtNombre: EditText
    private lateinit var txtDescripcion: EditText
    private lateinit var txtPrecio: EditText
    private lateinit var txtStock: EditText
    private lateinit var spnCategoria: Spinner
    private lateinit var btnAgregarProducto: Button
    private lateinit var btnEditarProducto: Button
    private lateinit var btnEliminarProducto: Button
    private lateinit var lvProductos: ListView

    // NUEVOS ELEMENTOS PARA STRATEGY PATTERN
    private lateinit var btnEstrategiaBasica: Button
    private lateinit var btnEstrategiaAvanzada: Button
    private lateinit var btnEstrategiaPermisiva: Button
    private lateinit var txtInfoEstrategia: TextView
    private lateinit var txtResultado: TextView

    // CLIENTE mantiene referencia al CONTEXTO
    private lateinit var nProducto: NProducto
    private lateinit var nCategoria: NCategoria
    private var productos: MutableList<DProducto> = mutableListOf()
    private var categorias: MutableList<DCategoria> = mutableListOf()
    private var productoSeleccionado: DProducto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pproducto)

        initViews()
        initBusinessLogic()
        setupEventListeners()
        listarProductos()
        listarCategorias()

        // CLIENTE configura estrategia inicial
        actualizarUIEstrategia()
    }

    private fun initViews() {
        //  TUS CONTROLES ORIGINALES
        txtNombre = findViewById(R.id.txtNombre)
        txtDescripcion = findViewById(R.id.txtDescripcion)
        txtPrecio = findViewById(R.id.txtPrecio)
        txtStock = findViewById(R.id.txtStock)
        spnCategoria = findViewById(R.id.spnCategoria)
        btnAgregarProducto = findViewById(R.id.btnAgregarProducto)
        btnEditarProducto = findViewById(R.id.btnEditarProducto)
        btnEliminarProducto = findViewById(R.id.btnEliminarProducto)
        lvProductos = findViewById(R.id.lvProductos)

        //  NUEVOS CONTROLES PARA STRATEGY PATTERN
        btnEstrategiaBasica = findViewById(R.id.btnEstrategiaBasica)
        btnEstrategiaAvanzada = findViewById(R.id.btnEstrategiaAvanzada)
        btnEstrategiaPermisiva = findViewById(R.id.btnEstrategiaPermisiva)
        txtInfoEstrategia = findViewById(R.id.txtInfoEstrategia)
        txtResultado = findViewById(R.id.txtResultado)
    }

    private fun initBusinessLogic() {
        //  CLIENTE crea el CONTEXTO
        nProducto = NProducto(this)
        nCategoria = NCategoria(this)
    }

    private fun setupEventListeners() {
        //  TUS EVENTOS ORIGINALES
        btnAgregarProducto.setOnClickListener { guardarProducto() }
        btnEditarProducto.setOnClickListener { guardarCambios() }
        btnEliminarProducto.setOnClickListener { eliminarProducto() }

        // NUEVOS EVENTOS PARA STRATEGY PATTERN
        btnEstrategiaBasica.setOnClickListener {
            nProducto.usarValidacionBasica()
            mostrarMensaje("🔧 Estrategia cambiada: BÁSICA")
            actualizarUIEstrategia()
        }

        btnEstrategiaAvanzada.setOnClickListener {
            nProducto.usarValidacionAvanzada()
            mostrarMensaje("🔧 Estrategia cambiada: AVANZADA")
            actualizarUIEstrategia()
        }

        btnEstrategiaPermisiva.setOnClickListener {
            nProducto.usarValidacionPermisiva()
            mostrarMensaje("🔧 Estrategia cambiada: PERMISIVA")
            actualizarUIEstrategia()
        }

        lvProductos.setOnItemClickListener { _, _, position, _ ->
            if (position < productos.size) {
                productoSeleccionado = productos[position]
                val producto = productoSeleccionado!!
                txtNombre.setText(producto.nombre)
                txtDescripcion.setText(producto.descripcion)
                txtPrecio.setText(producto.precio)
                txtStock.setText(producto.stock)

                // Seleccionar categoría en el spinner
                for (i in categorias.indices) {
                    if (categorias[i].id == producto.idCategoria) {
                        spnCategoria.setSelection(i)
                        break
                    }
                }

                mostrarMensaje("Producto seleccionado: ${producto.nombre}")
            }
        }
    }

    //  NUEVO MÉTODO PARA ACTUALIZAR UI DE ESTRATEGIA
    private fun actualizarUIEstrategia() {
        txtInfoEstrategia.text = "Estrategia actual: ${nProducto.obtenerEstrategiaActual()}"
    }

    //  MÉTODO ORIGINAL MODIFICADO PARA USAR STRATEGY PATTERN
    fun guardarProducto() {
        try {
            val nombre = txtNombre.text.toString().trim()
            val descripcion = txtDescripcion.text.toString().trim()
            val precio = txtPrecio.text.toString().trim()
            val stock = txtStock.text.toString().trim()
            val idx = spnCategoria.selectedItemPosition

            if (idx < 0 || idx >= categorias.size) {
                mostrarMensaje("Seleccione una categoría válida")
                return
            }

            val idCategoria = categorias[idx].id

            // ✅ CLIENTE USA EL CONTEXTO (QUE DELEGA A LA ESTRATEGIA)
            val resultado = nProducto.agregar(nombre, descripcion, precio, stock, idCategoria)

            // ✅ EL RESULTADO MUESTRA QUÉ ESTRATEGIA SE USÓ
            txtResultado.text = resultado
            mostrarMensaje(resultado)

            if (resultado.startsWith("✅")) {
                limpiarCampos()
                listarProductos()
            }

        } catch (e: Exception) {
            mostrarMensaje("Error: ${e.message}")
        }
    }

    // ✅ MÉTODO ORIGINAL MODIFICADO PARA USAR STRATEGY PATTERN
    fun guardarCambios() {
        try {
            val nombre = txtNombre.text.toString().trim()
            val descripcion = txtDescripcion.text.toString().trim()
            val precio = txtPrecio.text.toString().trim()
            val stock = txtStock.text.toString().trim()
            val idx = spnCategoria.selectedItemPosition

            if (productoSeleccionado == null) {
                mostrarMensaje("Seleccione un producto de la lista para actualizar")
                return
            }

            if (idx < 0 || idx >= categorias.size) {
                mostrarMensaje("Seleccione una categoría válida")
                return
            }

            val idCategoria = categorias[idx].id

            // ✅ CLIENTE USA EL CONTEXTO (QUE DELEGA A LA ESTRATEGIA)
            val resultado = nProducto.actualizar(productoSeleccionado!!.idProducto, nombre, descripcion, precio, stock, idCategoria)

            // ✅ EL RESULTADO MUESTRA QUÉ ESTRATEGIA SE USÓ
            txtResultado.text = resultado
            mostrarMensaje(resultado)

            if (resultado.startsWith("✅")) {
                limpiarCampos()
                listarProductos()
            }

        } catch (e: Exception) {
            mostrarMensaje("Error: ${e.message}")
        }
    }

    // ✅ MÉTODOS ORIGINALES SIN CAMBIOS
    fun eliminarProducto() {
        try {
            if (productoSeleccionado == null) {
                mostrarMensaje("Seleccione un producto de la lista para eliminar")
                return
            }

            // VERIFICAR SI EL PRODUCTO TIENE PEDIDOS ACTIVOS ASOCIADOS
            if (nProducto.tieneProductoEnPedidosActivos(productoSeleccionado!!.idProducto)) {
                val pedidosAsociados = nProducto.obtenerPedidosConProducto(productoSeleccionado!!.idProducto)
                val listaPedidos = if (pedidosAsociados.isNotEmpty()) {
                    pedidosAsociados.take(3).joinToString(", ") +
                            if (pedidosAsociados.size > 3) " y ${pedidosAsociados.size - 3} más..." else ""
                } else {
                    "pedidos activos"
                }

                mostrarMensaje("⚠️ No se puede eliminar el producto '${productoSeleccionado!!.nombre}' porque está asociado a $listaPedidos. Complete o cancele estos pedidos primero.")
                return
            }

            val ok = nProducto.eliminar(productoSeleccionado!!.idProducto)
            if (ok) {
                mostrarMensaje("✅ Producto eliminado exitosamente")
                limpiarCampos()
                listarProductos()
            } else {
                mostrarMensaje("❌ Error al eliminar producto")
            }
        } catch (e: Exception) {
            mostrarMensaje("❌ Error: ${e.message}")
        }
    }

    fun listarProductos() {
        try {
            productos.clear()
            productos.addAll(nProducto.obtenerProductos())

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                productos.map { "${it.idProducto} - ${it.nombre} - $${it.precio}" }
            )
            lvProductos.adapter = adapter
        } catch (e: Exception) {
            Toast.makeText(this, "Error al cargar productos: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun listarCategorias() {
        try {
            categorias.clear()
            categorias.addAll(nCategoria.getLista())

            val categoriasTexto = if (categorias.isEmpty()) {
                listOf("Sin categorías")
            } else {
                categorias.map { "${it.id} - ${it.nombre}" }
            }

            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoriasTexto)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnCategoria.adapter = adapter
        } catch (e: Exception) {
            mostrarMensaje("Error al cargar categorías: ${e.message}")
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun limpiarCampos() {
        txtNombre.setText("")
        txtDescripcion.setText("")
        txtPrecio.setText("")
        txtStock.setText("")
        spnCategoria.setSelection(0)
        productoSeleccionado = null
    }
}