package com.example.tiendavirtual_app.reporte

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavirtual_app.R
import com.example.tiendavirtual_app.pedido.negocio.NPedido
import com.example.tiendavirtual_app.pedido.negocio.NDetallePedido
import com.example.tiendavirtual_app.producto.negocio.NProducto
import com.example.tiendavirtual_app.categoria.negocio.NCategoria
import com.example.tiendavirtual_app.usuario.negocio.NUsuario
import java.text.SimpleDateFormat
import java.util.*

class PReporteActivity : AppCompatActivity() {

    // Componentes UI
    private lateinit var spnTipoReporte: Spinner
    private lateinit var dpFechaInicio: DatePicker
    private lateinit var dpFechaFin: DatePicker
    private lateinit var btnGenerar: Button
    private lateinit var lvResultados: ListView
    
    // Negocios reutilizados
    private lateinit var nPedido: NPedido
    private lateinit var nDetallePedido: NDetallePedido
    private lateinit var nProducto: NProducto
    private lateinit var nCategoria: NCategoria
    private lateinit var nUsuario: NUsuario

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preporte)
        
        initViews()
        initNegocios()
        setupSpinner()
        setupListeners()
    }

    private fun initViews() {
        spnTipoReporte = findViewById(R.id.spnTipoReporte)
        dpFechaInicio = findViewById(R.id.dpFechaInicio)
        dpFechaFin = findViewById(R.id.dpFechaFin)
        btnGenerar = findViewById(R.id.btnGenerar)
        lvResultados = findViewById(R.id.lvResultados)
    }

    private fun initNegocios() {
        nPedido = NPedido(this)
        nDetallePedido = NDetallePedido(this)
        nProducto = NProducto(this)
        nCategoria = NCategoria(this)
        nUsuario = NUsuario(this)
    }

    private fun setupSpinner() {
        val tiposReporte = listOf(
            "Ventas Totales",
            "Productos Más Vendidos", 
            "Productos por Categoría",
            "Pedidos por Usuario",
            "Ventas por Fecha"
        )
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tiposReporte)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnTipoReporte.adapter = adapter
    }

    private fun setupListeners() {
        btnGenerar.setOnClickListener { generarReporte() }
    }

    private fun generarReporte() {
        val tipoReporte = spnTipoReporte.selectedItem.toString()
        
        when (tipoReporte) {
            "Ventas Totales" -> mostrarVentasTotales()
            "Productos Más Vendidos" -> mostrarProductosMasVendidos()
            "Productos por Categoría" -> mostrarProductosPorCategoria()
            "Pedidos por Usuario" -> mostrarPedidosPorUsuario()
            "Ventas por Fecha" -> mostrarVentasPorFecha()
        }
    }

    private fun mostrarVentasTotales() {
        try {
            val totalVentas = nPedido.calcularTotalPedidos()
            val pedidos = nPedido.getLista()
            
            val resultados = mutableListOf<String>()
            resultados.add("=== REPORTE DE VENTAS TOTALES ===")
            resultados.add("Total de ventas: Bs ${String.format("%.2f", totalVentas)}")
            resultados.add("Número de pedidos: ${pedidos.size}")
            resultados.add("")
            
            pedidos.forEach { pedido ->
                val usuario = nUsuario.getLista().find { it.idUsuario == pedido.idUsuario.toLong() }
                resultados.add("${pedido.fechaPedido} - ${usuario?.nombre ?: "Usuario N/A"} - Bs ${String.format("%.2f", pedido.total)}")
            }
            
            mostrarResultados(resultados)
        } catch (e: Exception) {
            mostrarMensaje("Error al generar reporte: ${e.message}")
        }
    }

    private fun mostrarProductosMasVendidos() {
        try {
            val productos = nProducto.obtenerProductos()
            val resultados = mutableListOf<String>()
            resultados.add("=== PRODUCTOS MÁS VENDIDOS ===")
            resultados.add("")
            
            productos.forEach { producto ->
                resultados.add("${producto.nombre} - Stock: ${producto.stock} - Precio: Bs ${producto.precio}")
            }
            
            mostrarResultados(resultados)
        } catch (e: Exception) {
            mostrarMensaje("Error al generar reporte: ${e.message}")
        }
    }

    private fun mostrarProductosPorCategoria() {
        try {
            val categorias = nCategoria.getLista()
            val productos = nProducto.obtenerProductos()
            val pedidos = nPedido.getLista()
            val resultados = mutableListOf<String>()
            
            resultados.add("=== PRODUCTOS POR CATEGORÍA EN PEDIDOS ===")
            resultados.add("")
            
            categorias.forEach { categoria ->
                val productosCategoria = productos.filter { it.idCategoria == categoria.id }
                
                if (productosCategoria.isNotEmpty()) {
                    resultados.add("📁 CATEGORÍA: ${categoria.nombre}")
                    resultados.add("---")
                    
                    productosCategoria.forEach { producto ->
                        // Calcular cuántas veces se vendió este producto
                        var totalVendido = 0
                        var ingresoProducto = 0.0
                        
                        pedidos.forEach { pedido ->
                            val detalles = nDetallePedido.listarPorPedido(pedido.idPedido.toString())
                            detalles.filter { it.idProducto == producto.idProducto }.forEach { detalle ->
                                totalVendido += detalle.cantidad
                                ingresoProducto += detalle.subtotal
                            }
                        }
                        
                        resultados.add("  • ${producto.nombre}")
                        resultados.add("    Vendido: $totalVendido unidades")
                        resultados.add("    Ingresos: Bs ${String.format("%.2f", ingresoProducto)}")
                        resultados.add("    Stock actual: ${producto.stock}")
                        resultados.add("")
                    }
                }
            }
            
            mostrarResultados(resultados)
        } catch (e: Exception) {
            mostrarMensaje("Error al generar reporte: ${e.message}")
        }
    }

    private fun mostrarPedidosPorUsuario() {
        try {
            val usuarios = nUsuario.getLista()
            val pedidos = nPedido.getLista()
            val resultados = mutableListOf<String>()
            resultados.add("=== PEDIDOS POR USUARIO ===")
            resultados.add("")
            
            usuarios.forEach { usuario ->
                val pedidosUsuario = pedidos.filter { it.idUsuario == usuario.idUsuario.toInt() }
                val totalUsuario = pedidosUsuario.sumOf { it.total }
                
                resultados.add("Usuario: ${usuario.nombre}")
                resultados.add("Pedidos: ${pedidosUsuario.size}")
                resultados.add("Total gastado: Bs ${String.format("%.2f", totalUsuario)}")
                resultados.add("---")
            }
            
            mostrarResultados(resultados)
        } catch (e: Exception) {
            mostrarMensaje("Error al generar reporte: ${e.message}")
        }
    }

    private fun mostrarVentasPorFecha() {
        try {
            val fechaInicio = formatearFecha(dpFechaInicio)
            val fechaFin = formatearFecha(dpFechaFin)
            
            val pedidos = nPedido.getLista()
            val pedidosFiltrados = pedidos.filter { 
                // Filtro por fecha
                it.fechaPedido.contains(fechaInicio.substring(0, 10)) || 
                it.fechaPedido.contains(fechaFin.substring(0, 10))
            }
            
            val resultados = mutableListOf<String>()
            resultados.add("=== VENTAS POR FECHA ===")
            resultados.add("Desde: $fechaInicio")
            resultados.add("Hasta: $fechaFin")
            resultados.add("")
            
            val totalFecha = pedidosFiltrados.sumOf { it.total }
            resultados.add("Total en el período: Bs ${String.format("%.2f", totalFecha)}")
            resultados.add("Número de pedidos: ${pedidosFiltrados.size}")
            resultados.add("---")
            
            pedidosFiltrados.forEach { pedido ->
                resultados.add("${pedido.fechaPedido} - Bs ${String.format("%.2f", pedido.total)}")
            }
            
            mostrarResultados(resultados)
        } catch (e: Exception) {
            mostrarMensaje("Error al generar reporte: ${e.message}")
        }
    }

    private fun formatearFecha(datePicker: DatePicker): String {
        val calendar = Calendar.getInstance()
        calendar.set(datePicker.year, datePicker.month, datePicker.dayOfMonth)
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formato.format(calendar.time)
    }

    private fun mostrarResultados(resultados: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, resultados)
        lvResultados.adapter = adapter
    }

    private fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}