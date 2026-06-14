package com.example.tiendavirtual_app.usuario.negocio.validadores

import com.example.tiendavirtual_app.usuario.datos.DUsuario

/**
 * ValidarFormatoEmail - Handler Concreto
 * Valida que el email tenga un formato correcto
 * Segundo eslabón de la cadena de validación
 */
class ValidarFormatoEmail : ValidationHandler() {

    // Expresión regular para validar emails
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()

    /**
     * Implementa la lógica específica de validación de formato
     * Cada handler maneja su propia lógica
     */
    override fun handle(usuario: DUsuario): ValidationResult {
        // PASO 1: Verificar si este handler puede procesar la solicitud
        if (!usuario.email.matches(emailRegex)) {
            // Si falla la validación, retorna resultado negativo
            return ValidationResult(
                isValid = false,
                errorMessage = "El formato del email es inválido. Use: ejemplo@dominio.com",
                validatedBy = "ValidarFormatoEmail"
            )
        }

        // PASO 2: Si pasa la validación, delega al sucesor
        return if (_sucesor != null) {
            // Hay un sucesor, delega la solicitud
            _sucesor!!.handle(usuario)
        } else {
            // No hay más validadores, la validación es exitosa
            ValidationResult(
                isValid = true,
                errorMessage = "",
                validatedBy = "ValidarFormatoEmail"
            )
        }
    }
}