package com.example.tiendavirtual_app.usuario.negocio.validadores

import com.example.tiendavirtual_app.usuario.datos.DUsuario

/**
 * ValidarDatosObligatorios - Handler Concreto
 * Valida que los campos obligatorios no estén vacíos
 * Primer eslabón de la cadena de validación
 */
class ValidarDatosObligatorios : ValidationHandler() {

    /**
     * Implementa la lógica específica de validación
     * Cada handler maneja su propia lógica según lo discutido
     */
    override fun handle(usuario: DUsuario): ValidationResult {
        // PASO 1: Verificar si este handler puede procesar la solicitud
        if (usuario.nombre.isBlank() || usuario.email.isBlank()) {
            // Si falla la validación, retorna resultado negativo
            return ValidationResult(
                isValid = false,
                errorMessage = "Nombre y Email son campos obligatorios",
                validatedBy = "ValidarDatosObligatorios"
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
                validatedBy = "ValidarDatosObligatorios"
            )
        }
    }
}