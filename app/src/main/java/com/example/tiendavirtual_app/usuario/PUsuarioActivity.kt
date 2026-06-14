package com.example.tiendavirtual_app.usuario

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavirtual_app.R
import com.example.tiendavirtual_app.usuario.negocio.NUsuario

class PUsuarioActivity : AppCompatActivity() {

    private lateinit var txtNombreUsuario: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtDireccion: EditText
    private lateinit var txtTelefono: EditText
    private lateinit var lvUsuarios: ListView
    private lateinit var btnAgregarUsuario: Button
    private lateinit var btnEditarUsuario: Button
    private lateinit var btnEliminarUsuario: Button

    // ============================================
    // INSTANCIA DE LA CAPA DE NEGOCIO
    // Constructor: NUsuario(context)
    // Al instanciar NUsuario se inicializan:
    // 1. Patrón Strategy → estrategia SQLite por defecto
    // 2. Patrón Chain of Responsibility → cadena de validadores
    // ============================================
    private lateinit var nUsuario: NUsuario

    // Variable para mantener el usuario seleccionado en la lista
    private var usuarioSeleccionado: String? = null

    // ============================================
    // CICLO DE VIDA - INICIALIZACIÓN
    // ============================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pusuario)

        // INSTANCIAR LA CAPA DE NEGOCIO
        // Constructor inicializa ambos patrones:
        // - Strategy: SQLite como estrategia por defecto
        // - Chain: ValidarDatos → ValidarEmail → ValidarTelefono
        nUsuario = NUsuario(this)

        // ============================================
        // PATRÓN STRATEGY - Cambio de estrategia de BD
        // Descomentando esta línea se cambia de SQLite a Firebase
        // ============================================
        //nUsuario.cambiarABaseDatosFirebase("mi-proyecto-test")

        inicializarComponentes()
        configurarEventos()
        cargarUsuarios()

        // MOSTRAR información de la estrategia de BD activa
        val infoBD = nUsuario.obtenerParametroConexion()
        Toast.makeText(this, "BD: $infoBD", Toast.LENGTH_LONG).show()
    }
    private fun inicializarComponentes() {
        txtNombreUsuario = findViewById(R.id.txtNombreUsuario)
        txtEmail = findViewById(R.id.txtEmail)
        txtDireccion = findViewById(R.id.txtDireccion)
        txtTelefono = findViewById(R.id.txtTelefono)
        lvUsuarios = findViewById(R.id.lvUsuarios)
        btnAgregarUsuario = findViewById(R.id.btnAgregarUsuario)
        btnEditarUsuario = findViewById(R.id.btnEditarUsuario)
        btnEliminarUsuario = findViewById(R.id.btnEliminarUsuario)
    }

    // ============================================
    // CONFIGURACIÓN DE EVENTOS
    // ============================================
    private fun configurarEventos() {

        btnAgregarUsuario.setOnClickListener { agregarUsuario() }
        btnEditarUsuario.setOnClickListener { editarUsuario() }
        btnEliminarUsuario.setOnClickListener { eliminarUsuario() }
        lvUsuarios.setOnItemClickListener { _, _, position, _ ->
            val usuario = lvUsuarios.getItemAtPosition(position) as String
            seleccionarUsuario(usuario)
        }
    }

    // ============================================
    // OPERACIÓN: AGREGAR USUARIO
    // Patrón Chain of Responsibility en acción:
    // 1. Se capturan los datos del formulario
    // 2. Se delega a NUsuario.agregar()
    // 3. NUsuario ejecuta la cadena de validación
    // 4. Si pasa → persiste en BD (Strategy)
    // 5. Si falla → retorna mensaje específico del handler
    // ============================================
    private fun agregarUsuario() {
        // Capturar datos del formulario
        val nombre = txtNombreUsuario.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val direccion = txtDireccion.text.toString().trim()
        val telefono = txtTelefono.text.toString().trim()

        // LLAMADA A CAPA DE NEGOCIO
        // Internamente ejecuta: ValidarDatos → ValidarEmail → ValidarTelefono
        val resultado = nUsuario.agregar(nombre, email, direccion, telefono)

        if (resultado > 0) {
            //  ÉXITO: Cadena de validación aprobó y se persistió
            Toast.makeText(
                this,
                " Usuario agregado exitosamente (ID: $resultado)",
                Toast.LENGTH_SHORT
            ).show()
            limpiarCampos()
            cargarUsuarios()
        } else {
            // ❌ ERROR: Algún handler de la cadena rechazó la solicitud
            // Obtener mensaje específico del handler que falló
            val mensajeError = if (nUsuario.ultimoMensajeError.isNotEmpty()) {
                "❌ Error de validación:\n${nUsuario.ultimoMensajeError}"
            } else {
                "❌ Error al agregar usuario. Verifique los datos."
            }

            Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
        }
    }

    // ============================================
    // OPERACIÓN: EDITAR USUARIO
    // ============================================
    private fun editarUsuario() {
        // Validar que haya un usuario seleccionado
        if (usuarioSeleccionado == null) {
            Toast.makeText(
                this,
                "⚠️ Seleccione un usuario de la lista",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Extraer ID del usuario seleccionado
        val id = usuarioSeleccionado!!.split(" - ")[0].toLongOrNull()
        if (id == null) {
            Toast.makeText(
                this,
                "❌ Error: ID de usuario inválido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Capturar datos del formulario
        val nombre = txtNombreUsuario.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val direccion = txtDireccion.text.toString().trim()
        val telefono = txtTelefono.text.toString().trim()

        // LLAMADA A CAPA DE NEGOCIO
        // Internamente ejecuta: ValidarDatos → ValidarEmail → ValidarTelefono
        val resultado = nUsuario.actualizar(id, nombre, email, direccion, telefono)

        if (resultado) {
            // ✅ ÉXITO: Cadena de validación aprobó y se actualizó
            Toast.makeText(
                this,
                "✅ Usuario actualizado exitosamente",
                Toast.LENGTH_SHORT
            ).show()
            limpiarCampos()
            cargarUsuarios()
            usuarioSeleccionado = null
        } else {
            // ❌ ERROR: Algún handler de la cadena rechazó la solicitud
            // Obtener mensaje específico del handler que falló
            val mensajeError = if (nUsuario.ultimoMensajeError.isNotEmpty()) {
                "❌ Error de validación:\n${nUsuario.ultimoMensajeError}"
            } else {
                "❌ Error al actualizar usuario. Verifique los datos."
            }

            Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
        }
    }

    // ============================================
    // OPERACIÓN: ELIMINAR USUARIO
    // Solo valida que exista selección y delega a Negocio
    // ============================================
    private fun eliminarUsuario() {
        // Validar que haya un usuario seleccionado
        if (usuarioSeleccionado == null) {
            Toast.makeText(
                this,
                "⚠️ Seleccione un usuario de la lista",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Extraer ID del usuario seleccionado
        val id = usuarioSeleccionado!!.split(" - ")[0].toLongOrNull()
        if (id == null) {
            Toast.makeText(
                this,
                "❌ Error: ID de usuario inválido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // LLAMADA A CAPA DE NEGOCIO
        // Eliminar no requiere validación, solo verifica existencia
        val resultado = nUsuario.eliminar(id)

        if (resultado) {
            Toast.makeText(
                this,
                "✅ Usuario eliminado exitosamente",
                Toast.LENGTH_SHORT
            ).show()
            limpiarCampos()
            cargarUsuarios()
            usuarioSeleccionado = null
        } else {
            Toast.makeText(
                this,
                "❌ Error al eliminar usuario",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============================================
    // OPERACIÓN: SELECCIONAR USUARIO DE LA LISTA
    // Carga los datos del usuario en los campos de texto
    // ============================================
    private fun seleccionarUsuario(usuario: String) {
        usuarioSeleccionado = usuario

        // Parsear el string del formato: "ID - Nombre - Email - Dirección - Teléfono"
        val partes = usuario.split(" - ")
        if (partes.size >= 5) {
            txtNombreUsuario.setText(partes[1])
            txtEmail.setText(partes[2])
            txtDireccion.setText(partes[3])
            txtTelefono.setText(partes[4])
        }

        Toast.makeText(
            this,
            "📌 Usuario seleccionado: ${partes[1]}",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ============================================
    // OPERACIÓN: CARGAR LISTA DE USUARIOS
    // Obtiene usuarios desde la capa de Negocio
    // La capa de Negocio usa Patrón Strategy para obtenerlos
    // ============================================
    private fun cargarUsuarios() {
        // LLAMADA A CAPA DE NEGOCIO
        // Internamente usa dUsuarioContexto.getLista() (Strategy)
        val usuarios = nUsuario.listar()

        // Configurar adaptador para mostrar en ListView
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            usuarios
        )
        lvUsuarios.adapter = adapter
    }

    // ============================================
    // OPERACIÓN: LIMPIAR FORMULARIO
    // Resetea todos los campos de texto y la selección
    // ============================================
    private fun limpiarCampos() {
        txtNombreUsuario.text.clear()
        txtEmail.text.clear()
        txtDireccion.text.clear()
        txtTelefono.text.clear()
        usuarioSeleccionado = null
    }
}
