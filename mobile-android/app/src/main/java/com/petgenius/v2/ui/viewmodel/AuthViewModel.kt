package com.petgenius.v2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.petgenius.v2.data.repository.UserRepository
import com.petgenius.v2.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Secure Authentication ViewModel with Firebase integration
 * Implements proper validation, error handling, and state management
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser = userRepository.currentUser
    val isUserAuthenticated get() = userRepository.isUserAuthenticated

    /**
     * Register new user with validation
     */
    fun registerUser(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isRegistrationSuccessful = false
            )
            
            userRepository.registerUser(email, password, displayName)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegistrationSuccessful = true,
                        successMessage = "Cuenta creada exitosamente. Verifica tu email."
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegistrationSuccessful = false,
                        errorMessage = getUserFriendlyErrorMessage(exception)
                    )
                }
        }
    }

    /**
     * Sign in user with validation
     */
    fun signInUser(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isLoginSuccessful = false
            )
            
            userRepository.signInUser(email, password)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccessful = true,
                        successMessage = "Bienvenido de vuelta, ${user.username}!"
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccessful = false,
                        errorMessage = getUserFriendlyErrorMessage(exception)
                    )
                }
        }
    }

    /**
     * Accept terms and conditions with Firebase sync
     */
    fun acceptTerms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            userRepository.acceptTerms()
                .onSuccess { accepted ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isTermsAccepted = accepted,
                        successMessage = if (accepted) "Términos aceptados correctamente" else null
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Error al aceptar términos: ${getUserFriendlyErrorMessage(exception)}"
                    )
                }
        }
    }

    /**
     * Send password reset email
     */
    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            userRepository.sendPasswordResetEmail(email)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Se ha enviado un email para restablecer tu contraseña"
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getUserFriendlyErrorMessage(exception)
                    )
                }
        }
    }

    /**
     * Send email verification
     */
    fun sendEmailVerification() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            userRepository.sendEmailVerification()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Email de verificación enviado"
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getUserFriendlyErrorMessage(exception)
                    )
                }
        }
    }

    /**
     * Sign out user securely
     */
    fun signOut() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            userRepository.signOut()
                .onSuccess {
                    _uiState.value = AuthUiState() // Reset to initial state
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Error al cerrar sesión: ${getUserFriendlyErrorMessage(exception)}"
                    )
                }
        }
    }

    /**
     * Logout user (alias for signOut for compatibility)
     */
    fun logout() {
        signOut()
    }

    /**
     * Demo login for testing purposes
     */
    fun loginDemo(username: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isLoginSuccessful = false
            )
            
            // Simulate demo login - in real app you'd validate against your system
            if (username.isNotBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoginSuccessful = true,
                    successMessage = "Demo login exitoso para $username"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoginSuccessful = false,
                    errorMessage = "Por favor ingresa un nombre de usuario"
                )
            }
        }
    }

    /**
     * Update user password
     */
    fun updatePassword(newPassword: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            userRepository.updatePassword(newPassword)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Contraseña actualizada correctamente"
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = getUserFriendlyErrorMessage(exception)
                    )
                }
        }
    }

    /**
     * Delete user account completely
     */
    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            userRepository.deleteAccount()
                .onSuccess {
                    _uiState.value = AuthUiState() // Reset state after deletion
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Error al eliminar cuenta: ${getUserFriendlyErrorMessage(exception)}"
                    )
                }
        }
    }

    /**
     * Check if user setup is complete
     */
    suspend fun isUserFullySetup(): Boolean {
        return userRepository.isUserFullySetup()
    }

    /**
     * Check if email is verified
     */
    suspend fun isEmailVerified(): Boolean {
        return userRepository.isEmailVerified()
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * Clear success message
     */
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    /**
     * Reset login success state after navigation
     */
    fun resetLoginSuccess() {
        _uiState.value = _uiState.value.copy(isLoginSuccessful = false)
    }

    /**
     * Reset registration success state
     */
    fun resetRegistrationSuccess() {
        _uiState.value = _uiState.value.copy(isRegistrationSuccessful = false)
    }

    /**
     * Convert technical Firebase errors to user-friendly messages
     */
    private fun getUserFriendlyErrorMessage(exception: Throwable): String {
        val message = exception.message?.lowercase() ?: ""
        
        return when {
            message.contains("user-disabled") -> "Tu cuenta ha sido deshabilitada. Contacta soporte."
            message.contains("user-not-found") -> "No existe una cuenta con este email."
            message.contains("wrong-password") -> "Contraseña incorrecta."
            message.contains("invalid-email") -> "El formato del email es inválido."
            message.contains("email-already-in-use") -> "Ya existe una cuenta con este email."
            message.contains("weak-password") -> "La contraseña debe tener al menos 8 caracteres con mayúsculas, minúsculas, números y símbolos."
            message.contains("network") -> "Error de conexión. Verifica tu conexión a internet."
            message.contains("too-many-requests") -> "Demasiados intentos. Intenta de nuevo más tarde."
            message.contains("requires-recent-login") -> "Por seguridad, debes volver a autenticarte para esta acción."
            message.contains("validation") || message.contains("invalid") -> message
            else -> "Error inesperado. Intenta de nuevo."
        }
    }
}

/**
 * Enhanced UI State for secure authentication
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginSuccessful: Boolean = false,
    val isRegistrationSuccessful: Boolean = false,
    val isTermsAccepted: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)