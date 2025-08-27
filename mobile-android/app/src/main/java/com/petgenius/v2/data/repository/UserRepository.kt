package com.petgenius.v2.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.petgenius.v2.data.firebase.FirebaseAuthService
import com.petgenius.v2.data.firebase.FirestoreService
import com.petgenius.v2.data.validation.InputValidator
import com.petgenius.v2.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure User Repository with Firebase Authentication and validation
 * Replaces insecure demo authentication with proper Firebase Auth
 */
@Singleton
class UserRepository @Inject constructor(
    private val firebaseAuthService: FirebaseAuthService,
    private val firestoreService: FirestoreService,
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val TERMS_ACCEPTED_KEY = booleanPreferencesKey("terms_accepted")
        private val USER_SETUP_COMPLETE_KEY = booleanPreferencesKey("user_setup_complete")
        private val LAST_SYNC_TIME_KEY = stringPreferencesKey("last_sync_time")
    }

    /**
     * Current authenticated user with combined Firebase and local state
     */
    val currentUser: Flow<User?> = combine(
        firebaseAuthService.currentUserFlow,
        dataStore.data
    ) { firebaseUser, preferences ->
        firebaseUser?.let { fbUser ->
            User(
                id = fbUser.uid,
                username = fbUser.displayName ?: "Usuario",
                email = fbUser.email ?: "",
                isTermsAccepted = preferences[TERMS_ACCEPTED_KEY] ?: false,
                authToken = "", // Will be fetched when needed
                isEmailVerified = fbUser.isEmailVerified
            )
        }
    }

    /**
     * Check if user is authenticated
     */
    val isUserAuthenticated: Boolean
        get() = firebaseAuthService.isUserAuthenticated

    /**
     * Register new user with comprehensive validation
     */
    suspend fun registerUser(
        email: String,
        password: String,
        displayName: String
    ): Result<User> {
        // Validate inputs
        val emailValidation = InputValidator.validateEmail(email)
        val passwordValidation = InputValidator.validatePassword(password)
        val nameValidation = InputValidator.validateName(displayName, "nombre de usuario")
        
        val formValidation = InputValidator.validateForm(
            emailValidation, passwordValidation, nameValidation
        )
        
        if (!formValidation.isValid) {
            return Result.failure(Exception(formValidation.errorMessage))
        }

        return try {
            // Create Firebase account
            val result = firebaseAuthService.registerUser(
                emailValidation.sanitizedValue!!,
                passwordValidation.sanitizedValue!!,
                nameValidation.sanitizedValue!!
            )
            
            result.fold(
                onSuccess = { user ->
                    // Save user profile to Firestore
                    val firestoreResult = firestoreService.saveUserProfile(user)
                    firestoreResult.fold(
                        onSuccess = { Result.success(user) },
                        onFailure = { error -> Result.failure(error) }
                    )
                },
                onFailure = { error -> Result.failure(error) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign in user with validation
     */
    suspend fun signInUser(email: String, password: String): Result<User> {
        // Validate inputs
        val emailValidation = InputValidator.validateEmail(email)
        val passwordValidation = InputValidator.validatePassword(password)
        
        val formValidation = InputValidator.validateForm(emailValidation, passwordValidation)
        
        if (!formValidation.isValid) {
            return Result.failure(Exception(formValidation.errorMessage))
        }

        return try {
            val result = firebaseAuthService.signInUser(
                emailValidation.sanitizedValue!!,
                passwordValidation.sanitizedValue!!
            )
            
            result.fold(
                onSuccess = { user ->
                    // Sync user data from Firestore
                    syncUserDataFromFirestore(user.id)
                    Result.success(user)
                },
                onFailure = { error -> Result.failure(error) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign out user securely
     */
    suspend fun signOut(): Result<Unit> {
        return try {
            // Clear local data first
            dataStore.edit { preferences ->
                preferences.clear()
            }
            
            // Sign out from Firebase
            firebaseAuthService.signOut()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Accept terms and conditions
     */
    suspend fun acceptTerms(): Result<Boolean> {
        return try {
            val currentUser = firebaseAuthService.currentUser
            if (currentUser == null) {
                return Result.failure(Exception("Usuario no autenticado"))
            }

            // Update local state
            dataStore.edit { preferences ->
                preferences[TERMS_ACCEPTED_KEY] = true
                preferences[USER_SETUP_COMPLETE_KEY] = true
            }
            
            // Update Firestore
            val firestoreResult = firestoreService.updateTermsAcceptance(currentUser.uid, true)
            firestoreResult.fold(
                onSuccess = { Result.success(true) },
                onFailure = { error ->
                    // Rollback local state on failure
                    dataStore.edit { preferences ->
                        preferences[TERMS_ACCEPTED_KEY] = false
                        preferences[USER_SETUP_COMPLETE_KEY] = false
                    }
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Check if user setup is complete
     */
    suspend fun isUserFullySetup(): Boolean {
        return try {
            if (!firebaseAuthService.isUserAuthenticated) return false
            
            val preferences = dataStore.data.first()
            val termsAccepted = preferences[TERMS_ACCEPTED_KEY] ?: false
            val setupComplete = preferences[USER_SETUP_COMPLETE_KEY] ?: false
            
            termsAccepted && setupComplete
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Get current auth token
     */
    suspend fun getCurrentAuthToken(): Result<String> {
        return firebaseAuthService.refreshToken()
    }

    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val emailValidation = InputValidator.validateEmail(email)
        if (!emailValidation.isValid) {
            return Result.failure(Exception(emailValidation.errorMessage))
        }

        return firebaseAuthService.sendPasswordResetEmail(emailValidation.sanitizedValue!!)
    }

    /**
     * Update user password with validation
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> {
        val passwordValidation = InputValidator.validatePassword(newPassword)
        if (!passwordValidation.isValid) {
            return Result.failure(Exception(passwordValidation.errorMessage))
        }

        return firebaseAuthService.updatePassword(passwordValidation.sanitizedValue!!)
    }

    /**
     * Delete user account completely
     */
    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val currentUser = firebaseAuthService.currentUser
            if (currentUser == null) {
                return Result.failure(Exception("Usuario no autenticado"))
            }

            // Delete all user data from Firestore
            val deleteResult = firestoreService.deleteAllUserData(currentUser.uid)
            deleteResult.fold(
                onSuccess = {
                    // Clear local data
                    dataStore.edit { preferences ->
                        preferences.clear()
                    }
                    
                    // Delete Firebase account
                    firebaseAuthService.deleteAccount()
                },
                onFailure = { error -> Result.failure(error) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sync user data from Firestore
     */
    private suspend fun syncUserDataFromFirestore(userId: String) {
        try {
            val userResult = firestoreService.getUserProfile(userId)
            userResult.fold(
                onSuccess = { firestoreUser ->
                    firestoreUser?.let { user ->
                        dataStore.edit { preferences ->
                            preferences[TERMS_ACCEPTED_KEY] = user.isTermsAccepted
                            preferences[USER_SETUP_COMPLETE_KEY] = user.isTermsAccepted
                            preferences[LAST_SYNC_TIME_KEY] = System.currentTimeMillis().toString()
                        }
                    }
                },
                onFailure = { /* Ignore sync failures for now */ }
            )
        } catch (e: Exception) {
            // Ignore sync failures - user can still use the app
        }
    }

    /**
     * Check if email is verified
     */
    suspend fun isEmailVerified(): Boolean {
        return firebaseAuthService.currentUser?.isEmailVerified ?: false
    }

    /**
     * Send email verification
     */
    suspend fun sendEmailVerification(): Result<Unit> {
        return firebaseAuthService.sendEmailVerification()
    }

    /**
     * Re-authenticate user for sensitive operations
     */
    suspend fun reauthenticateUser(email: String, password: String): Result<Unit> {
        val emailValidation = InputValidator.validateEmail(email)
        val passwordValidation = InputValidator.validatePassword(password)
        
        val formValidation = InputValidator.validateForm(emailValidation, passwordValidation)
        if (!formValidation.isValid) {
            return Result.failure(Exception(formValidation.errorMessage))
        }

        return firebaseAuthService.reauthenticate(
            emailValidation.sanitizedValue!!,
            passwordValidation.sanitizedValue!!
        )
    }

    /**
     * Get user profile from Firestore
     */
    suspend fun getUserProfile(): Result<User?> {
        val currentUser = firebaseAuthService.currentUser
        return if (currentUser != null) {
            firestoreService.getUserProfile(currentUser.uid)
        } else {
            Result.failure(Exception("Usuario no autenticado"))
        }
    }
}