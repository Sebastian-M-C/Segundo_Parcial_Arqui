package com.example.tiendavirtual_app.usuario.negocio.validadores

import com.example.tiendavirtual_app.usuario.datos.DUsuario

/**
 * ValidarTelefono - Handler Concreto
 * Valida que el teléfono tenga un formato y longitud correctos
 * Tercer eslabón de la cadena de validación
 */
class ValidarTelefono : ValidationHandler() {

    // Expresión regular para validar que solo contenga números
    private val telefonoRegex = "^[0-9]+$".toRegex()
    private val longitudMinima = 7
    private val longitudMaxima = 15

    /**
     * Implementa la lógica específica de validación de teléfono
     * Cada handler maneja su propia lógica
     */
    override fun handle(usuario: DUsuario): ValidationResult {
        // PASO 1: Verificar si este handler puede procesar la solicitud

        // Si el teléfono está vacío, lo permitimos (campo opcional)
        if (usuario.telefono.isBlank()) {
            // Campo opcional vacío, pasa al siguiente
            return if (_sucesor != null) {
                _sucesor!!.handle(usuario)
            } else {
                ValidationResult(
                    isValid = true,
                    errorMessage = "",
                    validatedBy = "ValidarTelefono"
                )
            }
        }

        // Si tiene contenido, validamos formato
        if (!usuario.telefono.matches(telefonoRegex)) {
            return ValidationResult(
                isValid = false,
                errorMessage = "El teléfono solo debe contener números",
                validatedBy = "ValidarTelefono"
            )
        }

        // Validar longitud
        if (usuario.telefono.length < longitudMinima || usuario.telefono.length > longitudMaxima) {
            return ValidationResult(
                isValid = false,
                errorMessage = "El teléfono debe tener entre $longitudMinima y $longitudMaxima dígitos",
                validatedBy = "ValidarTelefono"
            )
        }

        // PASO 2: Si pasa todas las validaciones, delega al sucesor
        return if (_sucesor != null) {
            // Hay un sucesor, delega la solicitud
            _sucesor!!.handle(usuario)
        } else {
            // No hay más validadores, la validación es exitosa
            ValidationResult(
                isValid = true,
                errorMessage = "",
                validatedBy = "ValidarTelefono"
            )
        }
    }
}