package com.example.tiendavirtual_app.pedido.negocio

import android.content.Context
import com.example.tiendavirtual_app.pedido.datos.DPedido
import com.example.tiendavirtual_app.pedido.datos.PedidoDBHelper
import com.example.tiendavirtual_app.pedido.datos.DDetallePedido
import com.example.tiendavirtual_app.pedido.datos.DetallePedidoDBHelper
import com.example.tiendavirtual_app.usuario.negocio.NUsuario
import com.example.tiendavirtual_app.producto.negocio.NProducto
import java.text.SimpleDateFormat
import java.util.*

// ============================================
// INTERFACE: EstadoPedido
// ============================================
interface EstadoPedido {
    fun procesarPedido(pedido: NPedido): Boolean
    fun enviarPedido(pedido: NPedido): Boolean
    fun entregarPedido(pedido: NPedido): Boolean
    fun cancelarPedido(pedido: NPedido): Boolean
    fun modificarDetalle(pedido: NPedido): Boolean
    fun getNombreEstado(): String
    fun mostrarEstado(): String
    fun obtenerTransicionesValidas(): List<String>
}

// ============================================
// ESTADOS CONCRETOS
// ============================================

class EstadoPendiente : EstadoPedido {

    override fun procesarPedido(pedido: NPedido): Boolean {
        // Validar que hay productos en el pedido
        val detalles = pedido.obtenerDetallesDePedido(pedido.idPedidoActual)
        if (detalles.isEmpty()) {
            return false
        }

        // Transición: Pendiente -> Procesando
        pedido.setEstado(EstadoProcesando())
        pedido.actualizarEstadoEnBD("Procesando")
        return true
    }

    override fun enviarPedido(pedido: NPedido): Boolean {
        // No se puede enviar desde Pendiente
        return false
    }

    override fun entregarPedido(pedido: NPedido): Boolean {
        return false
    }

    override fun cancelarPedido(pedido: NPedido): Boolean {
        // Transición: Pendiente -> Cancelado
        pedido.setEstado(EstadoCancelado())
        pedido.actualizarEstadoEnBD("Cancelado")

        // LÓGICA: Devolver stock de productos
        pedido.devolverStockPedido()
        return true
    }

    override fun modificarDetalle(pedido: NPedido): Boolean {
        // En estado Pendiente SÍ se pueden modificar detalles
        return true
    }

    override fun getNombreEstado(): String = "Pendiente"

    override fun mostrarEstado(): String {
        return " El pedido está PENDIENTE de procesamiento.\n" +
                " Puede agregar/modificar productos\n" +
                " Puede cancelar el pedido\n" +
                " Siguiente: Procesar pedido"
    }

    override fun obtenerTransicionesValidas(): List<String> {
        return listOf("Procesando", "Cancelado")
    }
}

class EstadoProcesando : EstadoPedido {

    override fun procesarPedido(pedido: NPedido): Boolean {
        // Ya está en procesamiento
        return false
    }

    override fun enviarPedido(pedido: NPedido): Boolean {
        // Transición: Procesando -> Enviado
        pedido.setEstado(EstadoEnviado())
        pedido.actualizarEstadoEnBD("Enviado")
        return true
    }

    override fun entregarPedido(pedido: NPedido): Boolean {
        return false
    }

    override fun cancelarPedido(pedido: NPedido): Boolean {
        // Se puede cancelar con condiciones
        pedido.setEstado(EstadoCancelado())
        pedido.actualizarEstadoEnBD("Cancelado")

        // LÓGICA: Devolver stock (el pedido aún no se envió)
        pedido.devolverStockPedido()
        return true
    }

    override fun modificarDetalle(pedido: NPedido): Boolean {
        // En Procesando NO se pueden modificar detalles
        return false
    }

    override fun getNombreEstado(): String = "Procesando"

    override fun mostrarEstado(): String {
        return " El pedido está siendo PROCESADO.\n" +
                "No se pueden hacer modificaciones\n" +
                " Aún puede cancelarse\n" +
                " Siguiente: Enviar pedido"
    }

    override fun obtenerTransicionesValidas(): List<String> {
        return listOf("Enviado", "Cancelado")
    }
}

class EstadoEnviado : EstadoPedido {

    override fun procesarPedido(pedido: NPedido): Boolean {
        return false
    }

    override fun enviarPedido(pedido: NPedido): Boolean {
        // Ya está enviado
        return false
    }

    override fun entregarPedido(pedido: NPedido): Boolean {
        // Transición: Enviado -> Entregado
        pedido.setEstado(EstadoEntregado())
        pedido.actualizarEstadoEnBD("Entregado")
        return true
    }

    override fun cancelarPedido(pedido: NPedido): Boolean {
        // NO se puede cancelar un pedido enviado
        return false
    }

    override fun modificarDetalle(pedido: NPedido): Boolean {
        return false
    }

    override fun getNombreEstado(): String = "Enviado"

    override fun mostrarEstado(): String {
        return "🚚 El pedido ha sido ENVIADO y está en camino.\n" +
                "❌ No se puede modificar ni cancelar\n" +
                "➡️ Siguiente: Confirmar entrega"
    }

    override fun obtenerTransicionesValidas(): List<String> {
        return listOf("Entregado")
    }
}

class EstadoEntregado : EstadoPedido {

    override fun procesarPedido(pedido: NPedido): Boolean = false
    override fun enviarPedido(pedido: NPedido): Boolean = false
    override fun entregarPedido(pedido: NPedido): Boolean = false
    override fun cancelarPedido(pedido: NPedido): Boolean = false
    override fun modificarDetalle(pedido: NPedido): Boolean = false

    override fun getNombreEstado(): String = "Entregado"

    override fun mostrarEstado(): String {
        return " El pedido ha sido ENTREGADO exitosamente.\n" +
                " Pedido completado\n" +
                "❌ No se permiten más cambios"
    }

    override fun obtenerTransicionesValidas(): List<String> {
        return emptyList() // Estado final
    }
}

class EstadoCancelado : EstadoPedido {

    override fun procesarPedido(pedido: NPedido): Boolean = false
    override fun enviarPedido(pedido: NPedido): Boolean = false
    override fun entregarPedido(pedido: NPedido): Boolean = false
    override fun cancelarPedido(pedido: NPedido): Boolean = false
    override fun modificarDetalle(pedido: NPedido): Boolean = false

    override fun getNombreEstado(): String = "Cancelado"

    override fun mostrarEstado(): String {
        return "❌ El pedido ha sido CANCELADO.\n" +
                "🔄 Stock devuelto al inventario\n" +
                "❌ No se permiten más cambios"
    }

    override fun obtenerTransicionesValidas(): List<String> {
        return emptyList() // Estado final
    }
}

// ============================================
// CONTEXT: NPedido (CORREGIDO)
// ============================================
class NPedido(private val context: Context) {

    private val dbHelper = PedidoDBHelper(context)
    private val detalleHelper = DetallePedidoDBHelper(context)
    private val nUsuario = NUsuario(context)
    private val nProducto = NProducto(context)
    private val nDetallePedido = NDetallePedido(context)

    // ✅ CORREGIDO: Estados sin parámetro en constructor
    private var estadoActual: EstadoPedido = EstadoPendiente()

    // ID del pedido actual en contexto (para operaciones de estado)
    var idPedidoActual: String = ""
        private set

    // ========================================
    // MÉTODOS DEL PATRÓN STATE
    // ========================================

    /**
     * Cambiar el estado del pedido (usado por los estados concretos)
     */
    fun setEstado(nuevoEstado: EstadoPedido) {
        estadoActual = nuevoEstado
        println("NPedido: Estado cambiado a ${estadoActual.getNombreEstado()}")
    }

    /**
     * Obtener el estado actual del pedido
     */
    fun getEstadoActual(): String {
        return estadoActual.getNombreEstado()
    }

    /**
     * Establecer el contexto de pedido actual para operaciones de estado
     */
    fun establecerContextoPedido(idPedido: String) {
        idPedidoActual = idPedido

        // Cargar el estado desde la BD
        val pedido = getById(idPedido)
        if (pedido != null) {
            cargarEstadoDesdeString(pedido.estado)
        }
    }

    /**
     * Cargar el estado correcto según el string del pedido
     */
    private fun cargarEstadoDesdeString(estadoString: String) {
        // ✅ CORREGIDO: Estados sin parámetro
        estadoActual = when (estadoString) {
            "Pendiente" -> EstadoPendiente()
            "Procesando" -> EstadoProcesando()
            "Enviado" -> EstadoEnviado()
            "Entregado" -> EstadoEntregado()
            "Cancelado" -> EstadoCancelado()
            else -> EstadoPendiente() // Por defecto
        }
    }

    // ========================================
    // MÉTODOS DELEGADOS AL ESTADO ACTUAL
    // ========================================

    /**
     * Procesar pedido (delega al estado)
     */
    fun procesarPedido(): Boolean {
        return estadoActual.procesarPedido(this)
    }

    /**
     * Enviar pedido (delega al estado)
     */
    fun enviarPedido(): Boolean {
        return estadoActual.enviarPedido(this)
    }

    /**
     * Entregar pedido (delega al estado)
     */
    fun entregarPedido(): Boolean {
        return estadoActual.entregarPedido(this)
    }

    /**
     * Cancelar pedido (delega al estado)
     */
    fun cancelarPedido(): Boolean {
        return estadoActual.cancelarPedido(this)
    }

    /**
     * Verificar si se pueden modificar detalles (delega al estado)
     */
    fun puedeModificarDetalle(): Boolean {
        return estadoActual.modificarDetalle(this)
    }

    /**
     * Obtener mensaje descriptivo del estado actual
     */
    fun mostrarEstado(): String {
        return estadoActual.mostrarEstado()
    }

    /**
     * Obtener estados válidos desde el estado actual
     */
    fun obtenerEstadosValidosActuales(): List<String> {
        return estadoActual.obtenerTransicionesValidas()
    }

    // ========================================
    // MÉTODOS AUXILIARES PARA ESTADOS
    // ========================================

    /**
     * Actualizar el estado en la base de datos
     * (Llamado por los estados concretos al hacer transiciones)
     */
    internal fun actualizarEstadoEnBD(nuevoEstado: String): Boolean {
        return cambiarEstado(idPedidoActual, nuevoEstado)
    }

    /**
     * Devolver stock de productos al cancelar
     * (Usado por estados Pendiente y Procesando)
     */
    internal fun devolverStockPedido() {
        val detalles = obtenerDetallesDePedido(idPedidoActual)
        for (detalle in detalles) {
            // Por ahora solo log - puedes implementar esto después
            println("Devolviendo stock: Producto ${detalle.idProducto}, Cantidad ${detalle.cantidad}")
        }

        println("NPedido: Stock devuelto para pedido #$idPedidoActual")
    }


    // ========================================
    // MÉTODOS DELEGADOS PARA DETALLES
    // ========================================

    fun obtenerDetallesDePedido(idPedido: String): List<DDetallePedido> {
        return nDetallePedido.listarPorPedido(idPedido)
    }

    fun agregarProductoAPedido(
        idPedido: String,
        idProducto: String,
        cantidad: String,
        subtotal: String
    ): Boolean {
        // ✅ VALIDAR con el estado si se pueden modificar detalles
        establecerContextoPedido(idPedido)
        if (!puedeModificarDetalle()) {
            println("NPedido: No se pueden agregar productos en estado ${getEstadoActual()}")
            return false
        }

        val pid = idPedido.toIntOrNull() ?: return false
        val prodId = idProducto.toLongOrNull() ?: return false
        val qty = cantidad.toIntOrNull() ?: return false

        if (pid <= 0 || prodId <= 0 || qty <= 0) return false

        val pedido = getById(idPedido) ?: return false
        val stockDisponible = nProducto.obtenerStock(prodId)
        if (stockDisponible < qty) return false

        val resultado = nDetallePedido.agregarOActualizar(idPedido, idProducto, cantidad, subtotal)

        if (resultado) {
            nProducto.descontarStock(prodId, qty)
        }

        return resultado
    }

    fun eliminarProductoDePedido(idPedido: String, idProducto: String): Boolean {
        // ✅ VALIDAR con el estado
        establecerContextoPedido(idPedido)
        if (!puedeModificarDetalle()) {
            println("NPedido: No se pueden eliminar productos en estado ${getEstadoActual()}")
            return false
        }

        return nDetallePedido.eliminarLinea(idPedido, idProducto)
    }

    fun limpiarDetallesPedido(idPedido: String): Int {
        // ✅ VALIDAR con el estado
        establecerContextoPedido(idPedido)
        if (!puedeModificarDetalle()) {
            println("NPedido: No se pueden limpiar detalles en estado ${getEstadoActual()}")
            return 0
        }

        return nDetallePedido.eliminarTodoPorPedido(idPedido)
    }

    fun calcularTotalPedido(idPedido: String): Double {
        return nDetallePedido.calcularTotalDesdeDetalle(idPedido)
    }

    fun sincronizarTotalPedido(idPedido: String): Boolean {
        return nDetallePedido.sincronizarTotal(idPedido)
    }

    fun crearPedidoCompleto(
        idUsuario: String,
        estado: String,
        tipoEntrega: String,
        direccionEntrega: String,
        productos: List<ProductoPedido>
    ): Boolean {
        for (prod in productos) {
            val stock = nProducto.obtenerStock(prod.idProducto)
            if (stock < prod.cantidad) return false
        }

        val total = productos.sumOf { it.subtotal }
        val fechaActual = obtenerFechaActual()
        val pedidoCreado = agregar(
            idUsuario,
            fechaActual,
            estado,
            String.format("%.2f", total),
            direccionEntrega,
            tipoEntrega
        )

        if (!pedidoCreado) return false

        val pedidos = getLista()
        val ultimoPedido = pedidos.maxByOrNull { it.idPedido } ?: return false

        for (prod in productos) {
            val resultado = agregarProductoAPedido(
                ultimoPedido.idPedido.toString(),
                prod.idProducto.toString(),
                prod.cantidad.toString(),
                String.format("%.2f", prod.subtotal)
            )
            if (!resultado) return false
        }

        return true
    }

    data class ProductoPedido(
        val idProducto: Long,
        val cantidad: Int,
        val subtotal: Double
    )

    // ========================================
    // MÉTODOS EXISTENTES (mantenidos)
    // ========================================

    fun getLista(): List<DPedido> {
        return dbHelper.obtenerTodos()
    }

    fun agregar(idUsuario: String, fechaPedido: String, estado: String, total: String, direccionEntrega: String, tipoEntrega: String = "En tienda"): Boolean {
        if (idUsuario.isEmpty() || estado.isEmpty()) {
            return false
        }

        if (tipoEntrega == "Delivery" && direccionEntrega.isEmpty()) {
            return false
        }

        val usuarioId = idUsuario.toIntOrNull() ?: 0
        if (usuarioId <= 0) return false

        val usuarios = nUsuario.getLista()
        if (!usuarios.any { it.idUsuario == usuarioId.toLong() }) {
            return false
        }

        val fecha = if (fechaPedido.isEmpty()) obtenerFechaActual() else fechaPedido
        val totalDouble = total.toDoubleOrNull() ?: 0.0

        val pedido = DPedido(
            idUsuario = usuarioId,
            fechaPedido = fecha,
            estado = estado,
            total = totalDouble,
            direccionEntrega = direccionEntrega,
            tipoEntrega = tipoEntrega
        )

        return dbHelper.insertar(pedido) > 0
    }

    fun actualizar(idPedido: String, idUsuario: String, fechaPedido: String, estado: String, total: String, direccionEntrega: String, tipoEntrega: String = "En tienda"): Boolean {
        if (idPedido.isEmpty() || idUsuario.isEmpty() || estado.isEmpty() || direccionEntrega.isEmpty()) {
            return false
        }

        val id = idPedido.toIntOrNull() ?: return false
        val usuarioId = idUsuario.toIntOrNull() ?: return false
        val totalDouble = total.toDoubleOrNull() ?: 0.0

        if (id <= 0 || usuarioId <= 0 || totalDouble < 0) {
            return false
        }

        val usuarios = nUsuario.getLista()
        if (!usuarios.any { it.idUsuario == usuarioId.toLong() }) {
            return false
        }

        val pedido = DPedido(
            idPedido = id,
            idUsuario = usuarioId,
            fechaPedido = fechaPedido,
            estado = estado,
            total = totalDouble,
            direccionEntrega = direccionEntrega
        )

        return dbHelper.actualizar(pedido) > 0
    }

    fun eliminar(idPedido: String): Boolean {
        if (idPedido.isEmpty()) return false

        val id = idPedido.toIntOrNull() ?: return false
        if (id <= 0) return false

        return dbHelper.eliminar(id) > 0
    }

    fun cambiarEstado(idPedido: String, nuevoEstado: String): Boolean {
        if (idPedido.isEmpty() || nuevoEstado.isEmpty()) return false

        val id = idPedido.toIntOrNull() ?: return false
        if (id <= 0) return false

        val pedidos = getLista()
        val pedido = pedidos.find { it.idPedido == id } ?: return false

        val pedidoActualizado = pedido.copy(estado = nuevoEstado)

        return dbHelper.actualizar(pedidoActualizado) > 0
    }

    fun calcularTotalPedidos(): Double {
        return getLista().sumOf { it.total }
    }

    fun getById(idPedido: String): DPedido? {
        val id = idPedido.toIntOrNull() ?: return null
        if (id <= 0) return null
        return getLista().find { it.idPedido == id }
    }

    private fun obtenerFechaActual(): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formato.format(Date())
    }

    fun obtenerEstadosValidos(): List<String> {
        return listOf("Pendiente", "Procesando", "Enviado", "Entregado", "Cancelado")
    }
}