package com.example.tiendavirtual_app.pedido

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavirtual_app.R
import com.example.tiendavirtual_app.pedido.negocio.NPedido
import com.example.tiendavirtual_app.producto.negocio.NProducto
import com.example.tiendavirtual_app.producto.datos.DProducto
import com.example.tiendavirtual_app.usuario.negocio.NUsuario
import com.example.tiendavirtual_app.usuario.datos.DUsuario
import java.text.SimpleDateFormat
import java.util.*

class PPedidoActivity : AppCompatActivity() {
    
    // Capa de negocio
    private lateinit var nPedido: NPedido
    private lateinit var nProducto: NProducto
    private lateinit var nUsuario: NUsuario

    // Vistas principales
    private lateinit var spnUsuario: Spinner
    private lateinit var spnProducto: Spinner
    private lateinit var txtCantidad: EditText
    private lateinit var lvProductosSeleccionados: ListView
    private lateinit var txtSubtotal: TextView
    private lateinit var txtTotal: TextView
    private lateinit var spnTipoEntrega: Spinner
    private lateinit var txtDireccionEntrega: EditText
    private lateinit var spnEstado: Spinner
    private lateinit var lvPedidos: ListView
    private lateinit var txtTotalPedidos: TextView
    
    // Adaptadores
    private lateinit var adapterProductosSeleccionados: ArrayAdapter<String>
    private lateinit var adapterPedidos: ArrayAdapter<String>

    // Datos
    private var usuarios: List<DUsuario> = emptyList()
    private var productos: List<DProducto> = emptyList()
    private val productosSeleccionados = mutableListOf<ProductoSeleccionado>()
    
    // Variables para edición
    private var modoEdicion = false
    private var pedidoEnEdicion: com.example.tiendavirtual_app.pedido.datos.DPedido? = null

    // Clase interna para manejar productos seleccionados
    private data class ProductoSeleccionado(
        val producto: DProducto,
        val cantidad: Int,
        val subtotal: Double
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ppedido)

        try {
            initViews()
            initNegocio()
            initAdapters()
            initListeners()
            cargarDatos()
        } catch (e: Exception) {
            mostrarMensaje("Error al inicializar: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun initViews() {
        android.util.Log.d("PPedidoActivity", "Iniciando initViews()")
        
        spnUsuario = findViewById(R.id.spnUsuario)
        spnProducto = findViewById(R.id.spnProducto)
        txtCantidad = findViewById(R.id.txtCantidad)
        lvProductosSeleccionados = findViewById(R.id.lvProductosSeleccionados)
        txtSubtotal = findViewById(R.id.txtSubtotal)
        txtTotal = findViewById(R.id.txtTotal)
        spnTipoEntrega = findViewById(R.id.spnTipoEntrega)
        txtDireccionEntrega = findViewById(R.id.txtDireccionEntrega)
        spnEstado = findViewById(R.id.spnEstado)
        lvPedidos = findViewById(R.id.lvPedidos)
        txtTotalPedidos = findViewById(R.id.txtTotalPedidos)
        
        // Verificar que los elementos críticos no sean null
        android.util.Log.d("PPedidoActivity", "spnTipoEntrega: ${spnTipoEntrega != null}")
        android.util.Log.d("PPedidoActivity", "txtDireccionEntrega: ${txtDireccionEntrega != null}")
        android.util.Log.d("PPedidoActivity", "spnEstado: ${spnEstado != null}")
        android.util.Log.d("PPedidoActivity", "lvProductosSeleccionados: ${lvProductosSeleccionados != null}")
        android.util.Log.d("PPedidoActivity", "txtCantidad: ${txtCantidad != null}")
        android.util.Log.d("PPedidoActivity", "spnProducto: ${spnProducto != null}")
    }

    private fun initNegocio() {
        nPedido = NPedido(this)
        nProducto = NProducto(this)
        nUsuario = NUsuario(this)
    }

    private fun initAdapters() {
        adapterProductosSeleccionados = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf("(No hay productos seleccionados)") // Inicializar con texto
        )
        lvProductosSeleccionados.adapter = adapterProductosSeleccionados

        adapterPedidos = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf()
        )
        lvPedidos.adapter = adapterPedidos

        // Inicializar spinner de estados con layouts personalizados
        val estados = nPedido.obtenerEstadosValidos()
        val estadosAdapter = ArrayAdapter(this, R.layout.spinner_item, estados)
        estadosAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spnEstado.adapter = estadosAdapter

        // Inicializar spinner de tipo de entrega con layouts personalizados
        val tiposEntrega = listOf("En tienda", "Delivery")
        val tipoEntregaAdapter = ArrayAdapter(this, R.layout.spinner_item, tiposEntrega)
        tipoEntregaAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spnTipoEntrega.adapter = tipoEntregaAdapter
        
        android.util.Log.d("PPedidoActivity", "Configurado spnTipoEntrega con: $tiposEntrega")
        android.util.Log.d("PPedidoActivity", "spnTipoEntrega visibility: ${spnTipoEntrega.visibility}")
        
        // Forzar visibilidad de los elementos críticos
        spnTipoEntrega.visibility = android.view.View.VISIBLE
        spnEstado.visibility = android.view.View.VISIBLE
        android.util.Log.d("PPedidoActivity", "Forzada visibilidad de spinners")
        
        // Inicialmente ocultar dirección (por defecto "En tienda")
        txtDireccionEntrega.visibility = android.view.View.GONE
        android.util.Log.d("PPedidoActivity", "txtDireccionEntrega visibility inicial: ${txtDireccionEntrega.visibility}")
        android.util.Log.d("PPedidoActivity", "=== initAdapters completado ===")
    }

    private fun initListeners() {
        findViewById<Button>(R.id.btnAgregarProducto).setOnClickListener {
            agregarProductoALista()
        }
        
        findViewById<Button>(R.id.btnGuardarPedido).setOnClickListener {
            guardarPedido()
        }
        
        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            limpiarFormulario()
        }

        // Listener para eliminar producto de la lista
        lvProductosSeleccionados.setOnItemLongClickListener { _, _, position, _ ->
            eliminarProductoDeLista(position)
            true
        }

        // Listener para mostrar/ocultar dirección según tipo de entrega
        spnTipoEntrega.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val tipoEntrega = spnTipoEntrega.selectedItem?.toString() ?: "null"
                android.util.Log.d("PPedidoActivity", "=== OnItemSelected disparado ===")
                android.util.Log.d("PPedidoActivity", "Tipo entrega seleccionado: '$tipoEntrega' en position: $position")
                android.util.Log.d("PPedidoActivity", "Parent: $parent, view: $view, id: $id")
                android.util.Log.d("PPedidoActivity", "Spinner items count: ${spnTipoEntrega.adapter?.count ?: 0}")
                
                if (tipoEntrega == "Delivery") {
                    txtDireccionEntrega.visibility = android.view.View.VISIBLE
                    txtDireccionEntrega.hint = "Dirección de entrega (obligatoria para delivery)"
                    android.util.Log.d("PPedidoActivity", "MOSTRANDO campo de dirección")
                } else {
                    txtDireccionEntrega.visibility = android.view.View.GONE
                    android.util.Log.d("PPedidoActivity", "OCULTANDO campo de dirección")
                }
                android.util.Log.d("PPedidoActivity", "Nueva visibility: ${txtDireccionEntrega.visibility} (VISIBLE=${android.view.View.VISIBLE}, GONE=${android.view.View.GONE})")
                android.util.Log.d("PPedidoActivity", "txtDireccionEntrega es null: ${txtDireccionEntrega == null}")
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                android.util.Log.d("PPedidoActivity", "No hay selección en spnTipoEntrega")
            }
        })

        // Listener para editar pedido (click simple)
        lvPedidos.setOnItemClickListener { _, _, position, _ ->
            editarPedido(position)
        }

        // Listener para eliminar pedido (click largo)
        lvPedidos.setOnItemLongClickListener { _, _, position, _ ->
            eliminarPedido(position)
            true
        }

        // Variables para detectar doble click
        var lastClickTime = 0L
        val doubleClickThreshold = 500L

        // Sobrescribir el click simple para detectar doble click
        lvPedidos.setOnItemClickListener { _, _, position, _ ->
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime < doubleClickThreshold) {
                // Doble click - mostrar detalles
                mostrarDetallesPedido(position)
            } else {
                // Click simple - editar
                editarPedido(position)
            }
            lastClickTime = currentTime
        }

    }

    private fun cargarDatos() {
        cargarUsuarios()
        cargarProductos()
        cargarPedidos()
        actualizarTotalGeneral()
        
        // Test: Verificar elementos después de cargar datos
        android.util.Log.d("PPedidoActivity", "=== VERIFICACIÓN POST-CARGA ===")
        android.util.Log.d("PPedidoActivity", "spnTipoEntrega visible: ${spnTipoEntrega.visibility == android.view.View.VISIBLE}")
        android.util.Log.d("PPedidoActivity", "spnEstado visible: ${spnEstado.visibility == android.view.View.VISIBLE}")
        android.util.Log.d("PPedidoActivity", "txtDireccionEntrega visible: ${txtDireccionEntrega.visibility == android.view.View.VISIBLE}")
        android.util.Log.d("PPedidoActivity", "spnTipoEntrega items: ${spnTipoEntrega.adapter?.count ?: 0}")
        android.util.Log.d("PPedidoActivity", "spnEstado items: ${spnEstado.adapter?.count ?: 0}")
        
        // TEST: Forzar selección de Delivery para probar visibilidad
        android.util.Log.d("PPedidoActivity", "=== PRUEBA: Forzando selección de Delivery ===")
        spnTipoEntrega.setSelection(1) // Delivery está en posición 1
        
        // Verificar estado del ListView después de cargar datos
        verificarEstadoListView()
    }
    
    private fun verificarEstadoListView() {
        android.util.Log.d("PPedidoActivity", "=== VERIFICANDO ESTADO DE LISTVIEW ===")
        android.util.Log.d("PPedidoActivity", "ListView visibility: ${lvProductosSeleccionados.visibility} (VISIBLE=${android.view.View.VISIBLE})")
        android.util.Log.d("PPedidoActivity", "ListView height: ${lvProductosSeleccionados.height}")
        android.util.Log.d("PPedidoActivity", "ListView width: ${lvProductosSeleccionados.width}")
        android.util.Log.d("PPedidoActivity", "ListView adapter null: ${lvProductosSeleccionados.adapter == null}")
        android.util.Log.d("PPedidoActivity", "ListView adapter count: ${lvProductosSeleccionados.adapter?.count ?: -1}")
        android.util.Log.d("PPedidoActivity", "Lista productosSeleccionados size: ${productosSeleccionados.size}")
    }

    private fun cargarUsuarios() {
        try {
            usuarios = nUsuario.getLista()
            val textos = if (usuarios.isEmpty()) {
                listOf("Sin usuarios disponibles")
            } else {
                usuarios.map { "${it.nombre} - ${it.email}" }
            }

            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, textos)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnUsuario.adapter = adapter

        } catch (e: Exception) {
            mostrarMensaje("Error al cargar usuarios: ${e.message}")
        }
    }

    private fun cargarProductos() {
        try {
            productos = nProducto.obtenerProductos()
            val textos = if (productos.isEmpty()) {
                listOf("Sin productos disponibles")
            } else {
                productos.map { "${it.nombre} - Bs ${it.precio}" }
            }

            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, textos)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnProducto.adapter = adapter

        } catch (e: Exception) {
            mostrarMensaje("Error al cargar productos: ${e.message}")
        }
    }

    private fun cargarPedidos() {
        try {
            val pedidos = nPedido.getLista()
            val textos = pedidos.map { pedido ->
                val usuario = usuarios.find { it.idUsuario == pedido.idUsuario.toLong() }
                "Cliente: ${usuario?.nombre ?: "N/A"} | ${pedido.tipoEntrega} | Total: Bs ${pedido.total} | ${pedido.estado}"
            }

            adapterPedidos.clear()
            adapterPedidos.addAll(textos)
            adapterPedidos.notifyDataSetChanged()

        } catch (e: Exception) {
            mostrarMensaje("Error al cargar pedidos: ${e.message}")
        }
    }

    private fun agregarProductoALista() {
        android.util.Log.d("PPedidoActivity", "=== AGREGANDO PRODUCTO A LISTA ===")
        if (!validarSeleccionProducto()) return

        val productoIndex = spnProducto.selectedItemPosition
        val cantidad = txtCantidad.text.toString().toIntOrNull()
        android.util.Log.d("PPedidoActivity", "Producto index: $productoIndex, cantidad: $cantidad")
        android.util.Log.d("PPedidoActivity", "Productos disponibles: ${productos.size}")

        if (productoIndex < 0 || productoIndex >= productos.size) {
            android.util.Log.e("PPedidoActivity", "Index de producto inválido: $productoIndex")
            mostrarMensaje("Seleccione un producto válido")
            return
        }
        
        if (cantidad == null || cantidad <= 0) {
            android.util.Log.e("PPedidoActivity", "Cantidad inválida: $cantidad")
            mostrarMensaje("Ingrese una cantidad válida")
            return
        }
        
        val producto = productos[productoIndex]

        // ✅ VALIDAR STOCK DISPONIBLE
        val stockDisponible = nProducto.obtenerStock(producto.idProducto)
        
        // Calcular cantidad ya seleccionada de este producto
        val cantidadYaSeleccionada = productosSeleccionados
            .filter { it.producto.idProducto == producto.idProducto }
            .sumOf { it.cantidad }
            
        val cantidadTotal = cantidadYaSeleccionada + cantidad
        
        android.util.Log.d("PPedidoActivity", "Stock disponible: $stockDisponible, Ya seleccionado: $cantidadYaSeleccionada, Solicitado: $cantidad, Total: $cantidadTotal")
        
        if (cantidadTotal > stockDisponible) {
            mostrarMensaje("⚠️ Stock insuficiente para '${producto.nombre}'. Disponible: $stockDisponible, Ya seleccionado: $cantidadYaSeleccionada, Solicitado: $cantidad")
            return
        }

        val subtotal = producto.precio.toDouble() * cantidad.toDouble()

        // Verificar si el producto ya está en la lista
        val existeIndex = productosSeleccionados.indexOfFirst { it.producto.idProducto == producto.idProducto }

        if (existeIndex >= 0) {
            // Actualizar cantidad existente
            val existente = productosSeleccionados[existeIndex]
            val nuevaCantidad = existente.cantidad + cantidad
            val nuevoSubtotal = producto.precio.toDouble() * nuevaCantidad

            productosSeleccionados[existeIndex] = ProductoSeleccionado(producto, nuevaCantidad, nuevoSubtotal)
            mostrarMensaje("✅ Cantidad actualizada para ${producto.nombre} (Stock restante: ${stockDisponible - nuevaCantidad})")
        } else {
            // Agregar nuevo producto
            productosSeleccionados.add(ProductoSeleccionado(producto, cantidad, subtotal))
            mostrarMensaje("✅ ${producto.nombre} agregado al pedido (Stock restante: ${stockDisponible - cantidad})")
        }

        android.util.Log.d("PPedidoActivity", "Producto agregado. Total productos seleccionados: ${productosSeleccionados.size}")
        actualizarListaProductosSeleccionados()
        calcularTotales()
        verificarEstadoListView() // Verificar después de agregar
        txtCantidad.text.clear()
    }

    private fun eliminarProductoDeLista(position: Int) {
        if (position >= 0 && position < productosSeleccionados.size) {
            val producto = productosSeleccionados.removeAt(position)
            mostrarMensaje("${producto.producto.nombre} eliminado del pedido")
            actualizarListaProductosSeleccionados()
            calcularTotales()
        }
    }

    private fun actualizarListaProductosSeleccionados() {
        android.util.Log.d("PPedidoActivity", "=== ACTUALIZANDO LISTA DE PRODUCTOS SELECCIONADOS ===")
        android.util.Log.d("PPedidoActivity", "Productos seleccionados count: ${productosSeleccionados.size}")
        
        val textos = if (productosSeleccionados.isEmpty()) {
            listOf("(No hay productos seleccionados)")
        } else {
            productosSeleccionados.map { item ->
                "${item.producto.nombre} | Cant: ${item.cantidad} | Subtotal: Bs ${String.format("%.2f", item.subtotal)}"
            }
        }
        android.util.Log.d("PPedidoActivity", "Textos generados count: ${textos.size}")

        // Limpiar y agregar todos los elementos de una vez
        adapterProductosSeleccionados.clear()
        textos.forEach { texto ->
            adapterProductosSeleccionados.add(texto)
        }
        adapterProductosSeleccionados.notifyDataSetChanged()
        
        android.util.Log.d("PPedidoActivity", "Adapter count después de actualizar: ${adapterProductosSeleccionados.count}")
        android.util.Log.d("PPedidoActivity", "ListView adapter: ${lvProductosSeleccionados.adapter != null}")
        android.util.Log.d("PPedidoActivity", "ListView visibility: ${lvProductosSeleccionados.visibility}")
        android.util.Log.d("PPedidoActivity", "ListView height: ${lvProductosSeleccionados.height}")
        android.util.Log.d("PPedidoActivity", "ListView width: ${lvProductosSeleccionados.width}")
        
        // Forzar invalidación y actualización visual
        lvProductosSeleccionados.invalidateViews()
        lvProductosSeleccionados.requestLayout()
        android.util.Log.d("PPedidoActivity", "Forzada actualización visual de ListView")
        
        // Log para debug
        println("PPedidoActivity: Lista actualizada con ${productosSeleccionados.size} productos")
        textos.forEach { println("PPedidoActivity: $it") }
    }

    private fun calcularTotales() {
        val total = productosSeleccionados.sumOf { it.subtotal }

        txtSubtotal.text = "Bs ${String.format("%.2f", total)}"
        txtTotal.text = "Bs ${String.format("%.2f", total)}"
    }

    private fun guardarPedido() {
        if (!validarFormulario()) return

        try {
            if (modoEdicion) {
                actualizarPedidoExistente()
            } else {
                crearNuevoPedido()
            }
        } catch (e: Exception) {
            mostrarMensaje("Error al procesar el pedido: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun crearNuevoPedido() {
        val usuarioIndex = spnUsuario.selectedItemPosition
        val usuario = usuarios[usuarioIndex]
        val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val total = productosSeleccionados.sumOf { it.subtotal }
        val estadoSeleccionado = spnEstado.selectedItem.toString()
        val tipoEntrega = spnTipoEntrega.selectedItem.toString()
        val direccion = txtDireccionEntrega.text.toString().trim()

        // ✅ VALIDAR STOCK ANTES DE PROCESAR EL PEDIDO
        for (item in productosSeleccionados) {
            val stockDisponible = nProducto.obtenerStock(item.producto.idProducto)
            if (stockDisponible < item.cantidad) {
                mostrarMensaje("❌ Stock insuficiente para '${item.producto.nombre}'. Disponible: $stockDisponible, Solicitado: ${item.cantidad}")
                return
            }
        }

        // ✅ CORRECCIÓN: SIEMPRE crear pedido con estado "Pendiente" inicialmente
        val pedidoCreado = nPedido.agregar(
            usuario.idUsuario.toString(),
            fechaActual,
            "Pendiente", // ✅ SIEMPRE empezar como Pendiente
            String.format("%.2f", total),
            direccion,
            tipoEntrega
        )

        if (pedidoCreado) {
            // Obtener el ID del pedido recién creado
            val pedidos = nPedido.getLista()
            val ultimoPedido = pedidos.maxByOrNull { it.idPedido }

            if (ultimoPedido != null) {
                // ✅ IMPORTANTE: Establecer contexto ANTES de agregar productos
                nPedido.establecerContextoPedido(ultimoPedido.idPedido.toString())

                // Agregar los productos al detalle del pedido
                var detalleGuardado = true
                for (item in productosSeleccionados) {
                    val resultado = nPedido.agregarProductoAPedido(
                        ultimoPedido.idPedido.toString(),
                        item.producto.idProducto.toString(),
                        item.cantidad.toString(),
                        String.format("%.2f", item.subtotal)
                    )

                    if (!resultado) {
                        detalleGuardado = false
                        break
                    }
                }

                if (detalleGuardado) {
                    // ✅ SI el estado seleccionado NO es "Pendiente", cambiar estado después
                    if (estadoSeleccionado != "Pendiente") {
                        nPedido.establecerContextoPedido(ultimoPedido.idPedido.toString())

                        when (estadoSeleccionado) {
                            "Procesando" -> nPedido.procesarPedido()
                            "Enviado" -> {
                                nPedido.procesarPedido()
                                nPedido.enviarPedido()
                            }
                            "Entregado" -> {
                                nPedido.procesarPedido()
                                nPedido.enviarPedido()
                                nPedido.entregarPedido()
                            }
                            "Cancelado" -> nPedido.cancelarPedido()
                        }

                        // Actualizar estado en BD manualmente
                        nPedido.cambiarEstado(ultimoPedido.idPedido.toString(), estadoSeleccionado)
                    }

                    // Recargar productos para mostrar el stock actualizado
                    cargarProductos()

                    mostrarMensaje("✅ Pedido guardado correctamente como $estadoSeleccionado")
                    limpiarFormulario()
                    cargarPedidos()
                    actualizarTotalGeneral()
                } else {
                    mostrarMensaje("❌ Error al guardar el detalle del pedido")
                    // Opcional: Eliminar el pedido creado si fallan los detalles
                    nPedido.eliminar(ultimoPedido.idPedido.toString())
                }
            } else {
                mostrarMensaje("❌ Error al obtener el ID del pedido creado")
            }
        } else {
            mostrarMensaje("❌ Error al crear el pedido")
        }
    }
    
    private fun actualizarPedidoExistente() {
        val pedido = pedidoEnEdicion ?: return
        
        val usuarioIndex = spnUsuario.selectedItemPosition
        val usuario = usuarios[usuarioIndex]
        val total = productosSeleccionados.sumOf { it.subtotal }
        val estado = spnEstado.selectedItem.toString()
        val tipoEntrega = spnTipoEntrega.selectedItem.toString()
        val direccion = txtDireccionEntrega.text.toString().trim()

        // Actualizar datos del pedido
        val actualizado = nPedido.actualizar(
            pedido.idPedido.toString(),
            usuario.idUsuario.toString(),
            pedido.fechaPedido, // Mantener fecha original
            estado,
            String.format("%.2f", total),
            direccion,
            tipoEntrega
        )

        if (actualizado) {
            // Recalcular detalles (eliminar todos y agregar los nuevos)
            val pedidoId = pedido.idPedido.toString()
            
            // Eliminar detalles existentes
             nPedido.limpiarDetallesPedido(pedidoId)
            
            // Agregar detalles nuevos
            var detalleActualizado = true
            for (item in productosSeleccionados) {
                val resultado = nPedido.agregarProductoAPedido(
                    pedidoId,
                    item.producto.idProducto.toString(),
                    item.cantidad.toString(),
                    String.format("%.2f", item.subtotal)
                )

                if (!resultado) {
                    detalleActualizado = false
                    break
                }
            }

            if (detalleActualizado) {
                mostrarMensaje("✅ Pedido actualizado correctamente")
                limpiarFormulario()
                cargarPedidos()
                actualizarTotalGeneral()
            } else {
                mostrarMensaje("❌ Error al actualizar el detalle del pedido")
            }
        } else {
            mostrarMensaje("❌ Error al actualizar el pedido")
        }
    }

    private fun actualizarTotalGeneral() {
        val total = nPedido.calcularTotalPedidos()
        txtTotalPedidos.text = "Total de todos los pedidos: Bs ${String.format("%.2f", total)}"
    }

    private fun validarSeleccionProducto(): Boolean {
        return when {
            spnProducto.selectedItemPosition < 0 -> {
                mostrarMensaje("Seleccione un producto")
                false
            }
            txtCantidad.text.toString().trim().isEmpty() -> {
                mostrarMensaje("Ingrese la cantidad")
                false
            }
            else -> true
        }
    }

    private fun validarFormulario(): Boolean {
        val tipoEntrega = spnTipoEntrega.selectedItem.toString()
        val direccion = txtDireccionEntrega.text.toString().trim()
        
        return when {
            spnUsuario.selectedItemPosition < 0 -> {
                mostrarMensaje("Seleccione un cliente")
                false
            }
            productosSeleccionados.isEmpty() -> {
                mostrarMensaje("Agregue al menos un producto al pedido")
                false
            }
            tipoEntrega == "Delivery" && direccion.isEmpty() -> {
                mostrarMensaje("Ingrese la dirección de entrega para delivery")
                false
            }
            spnEstado.selectedItemPosition < 0 -> {
                mostrarMensaje("Seleccione un estado para el pedido")
                false
            }
            else -> true
        }
    }

    private fun limpiarFormulario() {
        spnUsuario.setSelection(0)
        spnProducto.setSelection(0)
        txtCantidad.text.clear()
        txtDireccionEntrega.text.clear()
        spnTipoEntrega.setSelection(0) // "En tienda" por defecto
        spnEstado.setSelection(0)

        productosSeleccionados.clear()
        actualizarListaProductosSeleccionados()
        calcularTotales()
        
        // Resetear modo edición
        modoEdicion = false
        pedidoEnEdicion = null
        findViewById<Button>(R.id.btnGuardarPedido).text = "Guardar Pedido"

        mostrarMensaje("Formulario limpiado")
    }
    
    // ====== FUNCIONALIDADES DE EDICIÓN Y ELIMINACIÓN ======
    
    private fun editarPedido(position: Int) {
        try {
            val pedidos = nPedido.getLista()
            if (position >= 0 && position < pedidos.size) {
                val pedido = pedidos[position]
                
                // Activar modo edición
                modoEdicion = true
                pedidoEnEdicion = pedido
                findViewById<Button>(R.id.btnGuardarPedido).text = "Actualizar Pedido"
                
                // Cargar datos del pedido en el formulario
                cargarDatosPedidoEnFormulario(pedido)
                
                mostrarMensaje("Pedido cargado para edición. Modifique y presione 'Actualizar Pedido'")
            }
        } catch (e: Exception) {
            mostrarMensaje("Error al cargar pedido: ${e.message}")
        }
    }
    
    private fun cargarDatosPedidoEnFormulario(pedido: com.example.tiendavirtual_app.pedido.datos.DPedido) {
        // Limpiar formulario primero
        productosSeleccionados.clear()
        
        // Seleccionar usuario
        val usuarioIndex = usuarios.indexOfFirst { it.idUsuario == pedido.idUsuario.toLong() }
        if (usuarioIndex >= 0) {
            spnUsuario.setSelection(usuarioIndex)
        }
        
        // Seleccionar estado
        val estados = nPedido.obtenerEstadosValidos()
        val estadoIndex = estados.indexOf(pedido.estado)
        if (estadoIndex >= 0) {
            spnEstado.setSelection(estadoIndex)
        }
        
        // Seleccionar tipo de entrega
        val tiposEntrega = listOf("En tienda", "Delivery")
        val tipoIndex = tiposEntrega.indexOf(pedido.tipoEntrega)
        if (tipoIndex >= 0) {
            spnTipoEntrega.setSelection(tipoIndex)
        }
        
        // Cargar dirección si es delivery
        if (pedido.tipoEntrega == "Delivery") {
            txtDireccionEntrega.visibility = android.view.View.VISIBLE
            txtDireccionEntrega.setText(pedido.direccionEntrega)
        }
        
        // Cargar detalles del pedido (productos)
        cargarDetallesPedido(pedido.idPedido.toString())
        
        android.util.Log.d("PPedidoActivity", "Pedido cargado: ${pedido.idPedido}")
    }
    
    private fun cargarDetallesPedido(idPedido: String) {
        try {
            val detalles = nPedido.obtenerDetallesDePedido(idPedido)
            
            for (detalle in detalles) {
                // Buscar el producto correspondiente
                val producto = productos.find { it.idProducto == detalle.idProducto }
                if (producto != null) {
                    val productoSeleccionado = ProductoSeleccionado(
                        producto = producto,
                        cantidad = detalle.cantidad,
                        subtotal = detalle.subtotal
                    )
                    productosSeleccionados.add(productoSeleccionado)
                }
            }
            
            // Actualizar la vista
            actualizarListaProductosSeleccionados()
            calcularTotales()
            
        } catch (e: Exception) {
            mostrarMensaje("Error al cargar detalles: ${e.message}")
        }
    }
    
    private fun eliminarPedido(position: Int) {
        try {
            val pedidos = nPedido.getLista()
            if (position >= 0 && position < pedidos.size) {
                val pedido = pedidos[position]
                
                // Mostrar diálogo de confirmación
                val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                builder.setTitle("Confirmar eliminación")
                builder.setMessage("¿Está seguro de eliminar el pedido #${pedido.idPedido}?\n\nCliente: ${obtenerNombreUsuario(pedido.idUsuario)}\nTotal: Bs ${String.format("%.2f", pedido.total)}\n\nEsta acción no se puede deshacer.")
                
                builder.setPositiveButton("Eliminar") { _, _ ->
                    ejecutarEliminacionPedido(pedido)
                }
                
                builder.setNegativeButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                
                builder.show()
            }
        } catch (e: Exception) {
            mostrarMensaje("Error: ${e.message}")
        }
    }
    
    private fun ejecutarEliminacionPedido(pedido: com.example.tiendavirtual_app.pedido.datos.DPedido) {
        try {
            val eliminado = nPedido.eliminar(pedido.idPedido.toString())
            
            if (eliminado) {
                mostrarMensaje("Pedido #${pedido.idPedido} eliminado correctamente")
                cargarPedidos() // Recargar lista
                actualizarTotalGeneral()
                
                // Si estaba editando este pedido, limpiar formulario
                if (modoEdicion && pedidoEnEdicion?.idPedido == pedido.idPedido) {
                    limpiarFormulario()
                }
            } else {
                mostrarMensaje("No se pudo eliminar el pedido")
            }
        } catch (e: Exception) {
            mostrarMensaje("Error al eliminar: ${e.message}")
        }
    }
    
    private fun obtenerNombreUsuario(idUsuario: Int): String {
        val usuario = usuarios.find { it.idUsuario == idUsuario.toLong() }
        return usuario?.nombre ?: "Usuario #$idUsuario"
    }
    
    // ====== VISTA DE DETALLES DE PEDIDO ======
    
    private fun mostrarDetallesPedido(position: Int) {
        try {
            val pedidos = nPedido.getLista()
            if (position >= 0 && position < pedidos.size) {
                val pedido = pedidos[position]
                val detalles = nPedido.obtenerDetallesDePedido(pedido.idPedido.toString())
                
                val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                builder.setTitle("Detalles del Pedido #${pedido.idPedido}")
                
                val mensaje = construirMensajeDetalles(pedido, detalles)
                builder.setMessage(mensaje)
                
                builder.setPositiveButton("Cerrar") { dialog, _ ->
                    dialog.dismiss()
                }
                
                builder.setNeutralButton("Editar") { _, _ ->
                    editarPedido(position)
                }
                
                builder.show()
            }
        } catch (e: Exception) {
            mostrarMensaje("Error al mostrar detalles: ${e.message}")
        }
    }
    
    private fun construirMensajeDetalles(
        pedido: com.example.tiendavirtual_app.pedido.datos.DPedido,
        detalles: List<com.example.tiendavirtual_app.pedido.datos.DDetallePedido>
    ): String {
        val sb = StringBuilder()
        
        // Información del pedido
        sb.appendLine("📋 INFORMACIÓN GENERAL")
        sb.appendLine("Cliente: ${obtenerNombreUsuario(pedido.idUsuario)}")
        sb.appendLine("Fecha: ${pedido.fechaPedido}")
        sb.appendLine("Estado: ${pedido.estado}")
        sb.appendLine("Entrega: ${pedido.tipoEntrega}")
        if (pedido.tipoEntrega == "Delivery") {
            sb.appendLine("Dirección: ${pedido.direccionEntrega}")
        }
        sb.appendLine("Total: Bs ${String.format("%.2f", pedido.total)}")
        sb.appendLine()
        
        // Productos del pedido
        if (detalles.isEmpty()) {
            sb.appendLine("🛒 PRODUCTOS")
            sb.appendLine("(No hay productos en este pedido)")
        } else {
            sb.appendLine("🛒 PRODUCTOS (${detalles.size})")
            for (detalle in detalles) {
                val producto = productos.find { it.idProducto == detalle.idProducto }
                val nombreProducto = producto?.nombre ?: "Producto #${detalle.idProducto}"
                sb.appendLine("• $nombreProducto")
                sb.appendLine("  Cantidad: ${detalle.cantidad}")
                sb.appendLine("  Subtotal: Bs ${String.format("%.2f", detalle.subtotal)}")
                sb.appendLine()
            }
        }
        
        sb.appendLine(" ACCIONES DISPONIBLES:")
        sb.appendLine("• Click simple: Editar pedido")
        sb.appendLine("• Click largo: Eliminar pedido")
        sb.appendLine("• Doble click: Ver detalles (esta ventana)")
        
        return sb.toString()
    }

    private fun mostrarMensaje(mensaje: String) {
        android.util.Log.d("PPedidoActivity", "MOSTRANDO MENSAJE: $mensaje")
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}