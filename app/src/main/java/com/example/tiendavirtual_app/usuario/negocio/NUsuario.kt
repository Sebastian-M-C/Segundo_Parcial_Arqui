package com.example.tiendavirtual_app.usuario.negocio

import android.content.Context
import com.example.tiendavirtual_app.usuario.datos.DUsuario
import com.example.tiendavirtual_app.usuario.datos.DUsuarioContexto
import com.example.tiendavirtual_app.usuario.datos.SQLiteUsuarioBD
import com.example.tiendavirtual_app.usuario.datos.FirebaseUsuarioBD
import com.example.tiendavirtual_app.usuario.negocio.validadores.ValidationHandler
import com.example.tiendavirtual_app.usuario.negocio.validadores.ValidarDatosObligatorios
import com.example.tiendavirtual_app.usuario.negocio.validadores.ValidarFormatoEmail
import com.example.tiendavirtual_app.usuario.negocio.validadores.ValidarTelefono

/**
 * NUsuario - CAPA DE NEGOCIO
 *
 * CLIENTE de dos patrones:
 * 1. Strategy Pattern (dUsuarioContexto) - para selección de BD
 * 2. Chain of Responsibility Pattern (validationChain) - para validación
 *
 * Responsabilidades:
 * - Aplicar lógica de negocio y validaciones
 * - Coordinar entre Presentación y Datos
 * - Gestionar estrategias de persistencia (Strategy)
 * - Ejecutar cadena de validación (Chain of Responsibility)
 */
class NUsuario(private val context: Context) {

    // ============================================
    // PATRÓN STRATEGY - Gestión de Base de Datos
    // ============================================
    private val dUsuarioContexto: DUsuarioContexto

    // ============================================
    // PATRÓN CHAIN OF RESPONSIBILITY - Validación
    // ============================================
    private val validationChain: ValidationHandler
    // Variable pública para exponer el último mensaje de error a la capa de Presentación
    var ultimoMensajeError: String = ""
        private set // Solo esta clase puede modificarlo

    init {
        // ============================================
        // INICIALIZAR PATRÓN STRATEGY
        // Por defecto usa SQLite como estrategia de persistencia
        // ============================================
        val estrategiaSQLite = SQLiteUsuarioBD(context)
        dUsuarioContexto = DUsuarioContexto(estrategiaSQLite)

        // ============================================
        // INICIALIZAR PATRÓN CHAIN OF RESPONSIBILITY
        // Construye la cadena: ValidarDatos → ValidarEmail → ValidarTelefono
        // ============================================
        validationChain = initializeValidationChain()
    }

    /**
     * Inicializa la cadena de validadores
     * Cadena: ValidarDatosObligatorios → ValidarFormatoEmail → ValidarTelefono
     */
    private fun initializeValidationChain(): ValidationHandler {
        // Crear los handlers concretos
        val validarDatos = ValidarDatosObligatorios()
        val validarEmail = ValidarFormatoEmail()
        val validarTelefono = ValidarTelefono()

        // Construir la cadena de responsabilidad
        validarDatos.setSucesor(validarEmail)
        validarEmail.setSucesor(validarTelefono)
        // validarTelefono no tiene sucesor (fin de la cadena)

        // Retornar el primer handler (punto de entrada de la cadena)
        return validarDatos
    }

    // ============================================
    // OPERACIONES CRUD CON VALIDACIÓN EN CADENA
    // ============================================

    /**
     * Agrega un usuario aplicando validación en cadena
     * PATRÓN CHAIN OF RESPONSIBILITY en acción
     *
     * Flujo:
     * 1. Ejecuta cadena de validación (Chain)
     * 2. Si pasa → Persiste en BD (Strategy)
     * 3. Si falla → Retorna -1 y guarda mensaje de error
     *
     * @return ID del usuario insertado, o -1 si hay error de validación
     */
    fun agregar(nombre: String, email: String, direccion: String, telefono: String): Long {
        // Limpiar mensaje de error anterior
        ultimoMensajeError = ""

        // Crear objeto temporal para validar
        val usuarioTemporal = DUsuario(
            nombre = nombre.trim(),
            email = email.trim(),
            direccion = direccion.trim(),
            telefono = telefono.trim()
        )

        // ============================================
        // EJECUTAR LA CADENA DE VALIDACIÓN
        // ValidarDatos → ValidarEmail → ValidarTelefono
        // ============================================
        val result = validationChain.handle(usuarioTemporal)

        // Verificar el resultado de la cadena
        if (!result.isValid) {
            // Validación falló - guardar mensaje para la capa de presentación
            ultimoMensajeError = result.errorMessage
            println("❌ [Chain] Validación falló en: ${result.validatedBy}")
            println("   Error: ${result.errorMessage}")
            return -1L // Código de error
        }

        // ============================================
        // VALIDACIÓN EXITOSA → PERSISTIR CON STRATEGY
        // ============================================
        println(" [Chain] Validación exitosa - Persistiendo con Strategy...")
        return dUsuarioContexto.agregar(
            usuarioTemporal.nombre,
            usuarioTemporal.email,
            usuarioTemporal.direccion,
            usuarioTemporal.telefono
        )
    }

    /**
     * Actualiza un usuario aplicando validación en cadena
     * PATRÓN CHAIN OF RESPONSIBILITY en acción
     *
     * Flujo idéntico a agregar(), pero actualiza registro existente
     *
     * @return true si se actualizó correctamente, false si hay error
     */
    fun actualizar(id: Long, nombre: String, email: String, direccion: String, telefono: String): Boolean {
        // Limpiar mensaje de error anterior
        ultimoMensajeError = ""

        // Crear objeto temporal para validar
        val usuarioTemporal = DUsuario(
            idUsuario = id,
            nombre = nombre.trim(),
            email = email.trim(),
            direccion = direccion.trim(),
            telefono = telefono.trim()
        )

        // ============================================
        // EJECUTAR LA CADENA DE VALIDACIÓN
        // ValidarDatos → ValidarEmail → ValidarTelefono
        // ============================================
        val result = validationChain.handle(usuarioTemporal)

        // Verificar el resultado de la cadena
        if (!result.isValid) {
            // Validación falló - guardar mensaje para la capa de presentación
            ultimoMensajeError = result.errorMessage
            println("❌ [Chain] Validación falló: ${result.errorMessage}")
            return false
        }

        // ============================================
        // VALIDACIÓN EXITOSA → ACTUALIZAR CON STRATEGY
        // ============================================
        println("✅ [Chain] Validación exitosa - Actualizando con Strategy...")
        return dUsuarioContexto.actualizar(
            id,
            usuarioTemporal.nombre,
            usuarioTemporal.email,
            usuarioTemporal.direccion,
            usuarioTemporal.telefono
        )
    }

    /**
     * Elimina un usuario
     * No requiere validación con Chain of Responsibility
     * Solo delega directamente a la capa de Datos (Strategy)
     */
    fun eliminar(id: Long): Boolean {
        return dUsuarioContexto.eliminar(id)
    }

    // ============================================
    // OPERACIONES DE CONSULTA (sin validación)
    // ============================================

    /**
     * Lista usuarios en formato String para la UI
     * Usa PATRÓN STRATEGY para obtener datos
     */
    fun listar(): List<String> {
        return dUsuarioContexto.getLista().map {
            "${it.idUsuario} - ${it.nombre} - ${it.email} - ${it.direccion} - ${it.telefono}"
        }
    }

    /**
     * Obtiene lista de usuarios como objetos DUsuario
     * Usa PATRÓN STRATEGY para obtener datos
     */
    fun getLista(): List<DUsuario> {
        return dUsuarioContexto.getLista()
    }

    // ============================================
    // GESTIÓN DEL PATRÓN STRATEGY
    // Cambio dinámico de estrategia de BD
    // ============================================

    /**
     * Cambia la estrategia de persistencia a Firebase
     * PATRÓN STRATEGY - Cambio dinámico de estrategia
     */
    fun cambiarABaseDatosFirebase(credenciales: String = "mi-proyecto-firebase") {
        val estrategiaFirebase = FirebaseUsuarioBD(credenciales)
        dUsuarioContexto.setEstrategiaBD(estrategiaFirebase)
        println("📊 [Strategy] Estrategia cambiada a: Firebase")
    }

    /**
     * Cambia la estrategia de persistencia a SQLite
     * PATRÓN STRATEGY - Cambio dinámico de estrategia
     */
    fun cambiarABaseDatosSQLite(context: Context) {
        val estrategiaSQLite = SQLiteUsuarioBD(context)
        dUsuarioContexto.setEstrategiaBD(estrategiaSQLite)
        println("📊 [Strategy] Estrategia cambiada a: SQLite")
    }

    // ============================================
    // MÉTODOS DE DEBUG Y MONITOREO
    // ============================================

    /**
     * Obtiene información de la estrategia de BD activa
     * Útil para debugging y testing
     */
    fun obtenerParametroConexion(): String {
        return dUsuarioContexto.obtenerParametro()
    }

    /**
     * Prueba el cambio de estrategia
     * Útil para debugging del patrón Strategy
     */
    fun probarCambioEstrategia(): String {
        val conexionActual = dUsuarioContexto.obtenerParametro()
        return "Estrategia activa: $conexionActual"
    }
}