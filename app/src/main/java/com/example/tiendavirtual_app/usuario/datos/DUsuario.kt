package com.example.tiendavirtual_app.usuario.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// ============================================
// MODELO DE DATOS
// ============================================
data class DUsuario(
    val idUsuario: Long = 0,
    val nombre: String,
    val email: String,
    val direccion: String,
    val telefono: String
) {
    companion object {
        const val table = "usuario"
    }
}

// ============================================
// INTERFACE STRATEGY (SGBD)
// Strategy puro: define TODAS las operaciones
// ============================================
interface EstrategiaBD {
    // Métodos de conexión (comunes)
    fun obtenerConexion(): Any
    fun obtenerParametro(): String

    // Métodos CRUD (algoritmos que varían según SGBD)
    fun getLista(): List<DUsuario>
    fun agregar(nombre: String, email: String, direccion: String, telefono: String): Long
    fun actualizar(id: Long, nombre: String, email: String, direccion: String, telefono: String): Boolean
    fun eliminar(id: Long): Boolean
}

// ============================================
// CONTEXTO (Gestor de SGBD)
// Strategy puro: SOLO DELEGA, no implementa lógica
// ============================================
class DUsuarioContexto(private var estrategiaBD: EstrategiaBD) {

    // Permite cambiar estrategia en tiempo de ejecución
    fun setEstrategiaBD(estrategia: EstrategiaBD) {
        this.estrategiaBD = estrategia
    }

    // ============================================
    // DELEGACIÓN PURA
    // ============================================

    fun obtenerConexion(): Any {
        return estrategiaBD.obtenerConexion()
    }

    fun obtenerParametro(): String {
        return estrategiaBD.obtenerParametro()
    }

    fun getLista(): List<DUsuario> {
        return estrategiaBD.getLista()
    }

    fun agregar(nombre: String, email: String, direccion: String, telefono: String): Long {
        return estrategiaBD.agregar(nombre, email, direccion, telefono)
    }

    fun actualizar(id: Long, nombre: String, email: String, direccion: String, telefono: String): Boolean {
        return estrategiaBD.actualizar(id, nombre, email, direccion, telefono)
    }

    fun eliminar(id: Long): Boolean {
        return estrategiaBD.eliminar(id)
    }
}

// ============================================
// ESTRATEGIA CONCRETA 1 - SQLite
// Implementa TODO el algoritmo de persistencia SQLite
// ============================================
class SQLiteUsuarioBD(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION),
    EstrategiaBD {

    private val credenciales = "SQLite_Local_DB"

    // ============================================
    // MÉTODOS DE CONEXIÓN
    // ============================================

    override fun obtenerConexion(): SQLiteDatabase {
        return writableDatabase
    }

    override fun obtenerParametro(): String {
        return "SGBD: SQLite | BD: $DB_NAME | Versión: $DB_VERSION | Credenciales: $credenciales"
    }

    // ============================================
    // ALGORITMO CRUD ESPECÍFICO DE SQLite
    // Cada estrategia implementa su propia lógica
    // ============================================

    override fun getLista(): List<DUsuario> {
        val lista = mutableListOf<DUsuario>()
        val db = obtenerConexion()

        db.rawQuery("SELECT * FROM ${DUsuario.table}", null).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    DUsuario(
                        cursor.getLong(cursor.getColumnIndexOrThrow("idUsuario")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("email")),
                        cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                    )
                )
            }
        }
        return lista
    }

    override fun agregar(nombre: String, email: String, direccion: String, telefono: String): Long {
        val db = obtenerConexion()
        val values = ContentValues().apply {
            put("nombre", nombre)
            put("email", email)
            put("direccion", direccion)
            put("telefono", telefono)
        }
        return db.insert(DUsuario.table, null, values)
    }

    override fun actualizar(id: Long, nombre: String, email: String, direccion: String, telefono: String): Boolean {
        val db = obtenerConexion()
        val values = ContentValues().apply {
            put("nombre", nombre)
            put("email", email)
            put("direccion", direccion)
            put("telefono", telefono)
        }
        return db.update(DUsuario.table, values, "idUsuario=?", arrayOf(id.toString())) > 0
    }

    override fun eliminar(id: Long): Boolean {
        val db = obtenerConexion()
        return db.delete(DUsuario.table, "idUsuario=?", arrayOf(id.toString())) > 0
    }

    // ============================================
    // Métodos propios de SQLiteOpenHelper
    // ============================================

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE ${DUsuario.table} (
                idUsuario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                email TEXT NOT NULL,
                direccion TEXT,
                telefono TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${DUsuario.table}")
        onCreate(db)
    }

    companion object {
        private const val DB_NAME = "app.db"
        private const val DB_VERSION = 1
    }
}

// ============================================
// ESTRATEGIA CONCRETA 2 - Firebase
// Implementa TODO el algoritmo de persistencia Firebase
// ============================================
class FirebaseUsuarioBD(private val credenciales: String) : EstrategiaBD {

    private val firebaseCredenciales = credenciales
    private var contadorId = 100L // Simulación de IDs

    // ============================================
    // MÉTODOS DE CONEXIÓN
    // ============================================

    override fun obtenerConexion(): Any {
        // En implementación real: Firebase.database.reference
        return "Conexión Firebase establecida - Proyecto: $firebaseCredenciales"
    }

    override fun obtenerParametro(): String {
        return "SGBD: Firebase Realtime Database | Proyecto: $firebaseCredenciales"
    }

    // ============================================
    // ALGORITMO CRUD ESPECÍFICO DE Firebase
    // Cada estrategia implementa su propia lógica
    // ============================================

    override fun getLista(): List<DUsuario> {
        // Simulación - En real: Firebase query
        println(" Firebase: GET lista de usuarios")
        return listOf(
            DUsuario(101, "Usuario Firebase 1", "user1@firebase.com", "Firebase St 1", "111111"),
            DUsuario(102, "Usuario Firebase 2", "user2@firebase.com", "Firebase St 2", "222222")
        )
    }

    override fun agregar(nombre: String, email: String, direccion: String, telefono: String): Long {
        // Simulación - En real: Firebase push()
        println(" Firebase: POST usuario - $nombre ($email)")
        contadorId++
        return contadorId
    }

    override fun actualizar(id: Long, nombre: String, email: String, direccion: String, telefono: String): Boolean {
        // Simulación - En real: Firebase updateChildren()
        println(" Firebase: PUT usuario ID $id - $nombre")
        return true
    }

    override fun eliminar(id: Long): Boolean {
        // Simulación - En real: Firebase removeValue()
        println(" Firebase: DELETE usuario ID $id")
        return true
    }
}