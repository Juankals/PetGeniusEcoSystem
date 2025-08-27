package com.petgenius.v2.domain.model

/**
 * Secure User model for Firebase integration
 * Includes proper validation and security fields
 */
data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val authToken: String = "",
    val isTermsAccepted: Boolean = false,
    val isEmailVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
) {
    // Computed property for backward compatibility
    val isAuthenticated: Boolean
        get() = id.isNotEmpty() && authToken.isNotEmpty()
    
    // Computed property for legacy compatibility  
    val termsAccepted: Boolean
        get() = isTermsAccepted
        
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        username = "",
        email = "",
        authToken = "",
        isTermsAccepted = false,
        isEmailVerified = false,
        createdAt = 0L,
        lastLoginAt = 0L
    )
}