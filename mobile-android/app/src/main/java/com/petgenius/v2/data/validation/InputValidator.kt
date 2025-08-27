package com.petgenius.v2.data.validation

/**
 * Comprehensive input validation utility for PetGenius application
 * Prevents injection attacks, validates formats, and enforces security constraints
 */
object InputValidator {
    
    // Security constraints
    private const val MAX_USERNAME_LENGTH = 50
    private const val MIN_USERNAME_LENGTH = 3
    private const val MAX_MESSAGE_LENGTH = 2000
    private const val MAX_NAME_LENGTH = 100
    
    // Regex patterns for validation
    private val EMAIL_PATTERN = Regex(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    )
    private val USERNAME_PATTERN = Regex("^[a-zA-Z0-9_-]+$")
    private val SAFE_TEXT_PATTERN = Regex("^[\\p{L}\\p{N}\\s.,!?'-]+$")
    
    // Dangerous patterns to detect injection attempts
    private val DANGEROUS_PATTERNS = listOf(
        "<script",
        "javascript:",
        "eval(",
        "document.cookie",
        "localStorage",
        "sessionStorage",
        "innerHTML",
        "onclick=",
        "onerror=",
        "onload="
    )
    
    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null,
        val sanitizedValue: String? = null
    )
    
    /**
     * Validates email address format and security
     */
    fun validateEmail(email: String?): ValidationResult {
        if (email.isNullOrBlank()) {
            return ValidationResult(false, "El email es requerido")
        }
        
        val trimmedEmail = email.trim()
        
        if (trimmedEmail.length > 254) {
            return ValidationResult(false, "El email es demasiado largo")
        }
        
        if (!EMAIL_PATTERN.matches(trimmedEmail)) {
            return ValidationResult(false, "Formato de email inválido")
        }
        
        if (containsDangerousPatterns(trimmedEmail)) {
            return ValidationResult(false, "El email contiene caracteres no válidos")
        }
        
        return ValidationResult(true, sanitizedValue = trimmedEmail.lowercase())
    }
    
    /**
     * Validates username with security constraints
     */
    fun validateUsername(username: String?): ValidationResult {
        if (username.isNullOrBlank()) {
            return ValidationResult(false, "El nombre de usuario es requerido")
        }
        
        val trimmedUsername = username.trim()
        
        if (trimmedUsername.length < MIN_USERNAME_LENGTH) {
            return ValidationResult(false, "El nombre de usuario debe tener al menos $MIN_USERNAME_LENGTH caracteres")
        }
        
        if (trimmedUsername.length > MAX_USERNAME_LENGTH) {
            return ValidationResult(false, "El nombre de usuario no puede exceder $MAX_USERNAME_LENGTH caracteres")
        }
        
        if (!USERNAME_PATTERN.matches(trimmedUsername)) {
            return ValidationResult(false, "El nombre de usuario solo puede contener letras, números, guiones y guiones bajos")
        }
        
        if (containsDangerousPatterns(trimmedUsername)) {
            return ValidationResult(false, "El nombre de usuario contiene caracteres no válidos")
        }
        
        return ValidationResult(true, sanitizedValue = trimmedUsername)
    }
    
    /**
     * Validates password with security requirements
     */
    fun validatePassword(password: String?): ValidationResult {
        if (password.isNullOrBlank()) {
            return ValidationResult(false, "La contraseña es requerida")
        }
        
        if (password.length < 8) {
            return ValidationResult(false, "La contraseña debe tener al menos 8 caracteres")
        }
        
        if (password.length > 128) {
            return ValidationResult(false, "La contraseña es demasiado larga")
        }
        
        // Check for at least one uppercase, lowercase, number, and special character
        val hasUppercase = password.any { it.isUpperCase() }
        val hasLowercase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecialChar = password.any { !it.isLetterOrDigit() }
        
        if (!hasUppercase || !hasLowercase || !hasDigit || !hasSpecialChar) {
            return ValidationResult(
                false, 
                "La contraseña debe contener al menos: 1 mayúscula, 1 minúscula, 1 número y 1 carácter especial"
            )
        }
        
        return ValidationResult(true, sanitizedValue = password)
    }
    
    /**
     * Validates chat messages and general text input
     */
    fun validateMessage(message: String?): ValidationResult {
        if (message.isNullOrBlank()) {
            return ValidationResult(false, "El mensaje no puede estar vacío")
        }
        
        val trimmedMessage = message.trim()
        
        if (trimmedMessage.length > MAX_MESSAGE_LENGTH) {
            return ValidationResult(false, "El mensaje no puede exceder $MAX_MESSAGE_LENGTH caracteres")
        }
        
        if (containsDangerousPatterns(trimmedMessage)) {
            return ValidationResult(false, "El mensaje contiene contenido no válido")
        }
        
        // Allow broader character set for messages but still validate
        val sanitized = sanitizeText(trimmedMessage)
        return ValidationResult(true, sanitizedValue = sanitized)
    }
    
    /**
     * Validates general name fields (breed names, etc.)
     */
    fun validateName(name: String?, fieldName: String = "nombre"): ValidationResult {
        if (name.isNullOrBlank()) {
            return ValidationResult(false, "El $fieldName es requerido")
        }
        
        val trimmedName = name.trim()
        
        if (trimmedName.length > MAX_NAME_LENGTH) {
            return ValidationResult(false, "El $fieldName no puede exceder $MAX_NAME_LENGTH caracteres")
        }
        
        if (!SAFE_TEXT_PATTERN.matches(trimmedName)) {
            return ValidationResult(false, "El $fieldName contiene caracteres no válidos")
        }
        
        if (containsDangerousPatterns(trimmedName)) {
            return ValidationResult(false, "El $fieldName contiene contenido no válido")
        }
        
        return ValidationResult(true, sanitizedValue = trimmedName)
    }
    
    /**
     * Detects potentially dangerous patterns in input
     */
    private fun containsDangerousPatterns(input: String): Boolean {
        val lowercaseInput = input.lowercase()
        return DANGEROUS_PATTERNS.any { pattern ->
            lowercaseInput.contains(pattern.lowercase())
        }
    }
    
    /**
     * Sanitizes text by removing potential XSS vectors
     */
    private fun sanitizeText(text: String): String {
        return text
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("&", "&amp;")
            .trim()
    }
    
    /**
     * Validates multiple fields and returns combined result
     */
    fun validateForm(vararg validations: ValidationResult): ValidationResult {
        val errors = validations.filter { !it.isValid }
        
        return if (errors.isEmpty()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errors.joinToString(", ") { it.errorMessage ?: "Error desconocido" })
        }
    }
}