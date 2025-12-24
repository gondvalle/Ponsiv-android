package com.ponsiv.core.util

object Validation {
    private val emailPattern = Regex(
        "[a-zA-Z0-9+._%\\-]{1,256}" +
                "@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && emailPattern.matches(email)
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    fun isValidName(name: String): Boolean {
        return name.isNotBlank() && name.length >= 2
    }

    fun isValidHandle(handle: String): Boolean {
        return handle.isNotBlank() &&
                handle.length >= 3 &&
                handle.all { it.isLetterOrDigit() || it == '_' }
    }

    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<String> = emptyList()
    )

    fun validateLoginCredentials(email: String, password: String): ValidationResult {
        val errors = mutableListOf<String>()

        if (!isValidEmail(email)) {
            errors.add("El correo electrónico no es válido")
        }

        if (!isValidPassword(password)) {
            errors.add("La contraseña debe tener al menos 6 caracteres")
        }

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }

    fun validateSignUpCredentials(
        email: String,
        password: String,
        name: String,
        handle: String
    ): ValidationResult {
        val errors = mutableListOf<String>()

        if (!isValidEmail(email)) {
            errors.add("El correo electrónico no es válido")
        }

        if (!isValidPassword(password)) {
            errors.add("La contraseña debe tener al menos 6 caracteres")
        }

        if (!isValidName(name)) {
            errors.add("El nombre debe tener al menos 2 caracteres")
        }

        if (!isValidHandle(handle)) {
            errors.add("El handle debe tener al menos 3 caracteres y solo letras, números o guiones bajos")
        }

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }
}
