package com.example.tiendavirtual_app.usuario.negocio.validadores

import com.example.tiendavirtual_app.usuario.datos.DUsuario

/**
 * ValidationHandler - Clase Base Abstracta
 * Define la interfaz común y mantiene referencia al sucesor en la cadena
 */
abstract class ValidationHandler {

    // Referencia al siguiente handler en la cadena
    protected var _sucesor: ValidationHandler? = null

    /**
     * Establece el siguiente handler en la cadena
     */
    fun setSucesor(handler: ValidationHandler): ValidationHandler {
        _sucesor = handler
        return handler
    }

    /**
     * Método abstracto para manejar la validación
     * Cada handler concreto implementa su propia lógica
     */
    abstract fun handle(usuario: DUsuario): ValidationResult

    /**
     * Clase de datos para el resultado de validación
     */
    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String = "",
        val validatedBy: String = ""
    )
}