package com.example.uniTask_app.utils

import android.util.Patterns

object ValidationUtils {

    fun validateName(name: String): ValidationResult {
        val nameWithoutSpaces = name.replace(" ", "")
        return when {
            name.isBlank() -> ValidationResult(false, "El nombre es requerido")
            !name.matches(Regex("^[a-zA-Z\\s]+$")) -> ValidationResult(false, "El nombre solo debe contener letras y espacios")
            else -> ValidationResult(true, "")
        }
    }

    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult(false, "Email is required")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> ValidationResult(false, "Please enter a valid email address")
            !email.endsWith(".com", ignoreCase = true) -> ValidationResult(false, "Email must end with .com")
            else -> ValidationResult(true, "")
        }
    }

    fun validatePhone(phone: String): ValidationResult {
        val cleanPhone = phone.replace("+593", "").trim()
        return when {
            phone.isBlank() -> ValidationResult(false, "El telefono es requerido")
            cleanPhone.length != 10 -> ValidationResult(false, "El telefono debe tener exactamente 10 digitos")
            !cleanPhone.matches(Regex("^[0-9]+$")) -> ValidationResult(false, "El numero de telefono debe de contener solo digitos")
            else -> ValidationResult(true, "")
        }
    }

    // Updated password validation to match backend pattern
    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult(false, "La contraseña es requerida")
            password.length < 6 -> ValidationResult(false, "La contraeña debe de tener almenos 6 caracteres")
            !password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@#\$%^&+=!]{6,}$")) ->
                ValidationResult(false, "Password must include letters and numbers")
            else -> ValidationResult(true, "")
        }
    }

    fun validateCompanyCode(companyCode: String, isRequired: Boolean = false): ValidationResult {
        return when {
            isRequired && companyCode.isBlank() -> ValidationResult(false, "La compania es requerida")
            companyCode.isNotBlank() && companyCode.length < 3 -> ValidationResult(false, "El codigo de la compania debe de tener almenos 3 caracteres")
            else -> ValidationResult(true, "")
        }
    }

    fun formatPhoneNumber(phone: String): String {
        val cleanPhone = phone.replace("+593", "").replace(" ", "").trim()
        return if (cleanPhone.length == 10 && cleanPhone.matches(Regex("^[0-9]+$"))) {
            "+593$cleanPhone"
        } else {
            phone
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String
)