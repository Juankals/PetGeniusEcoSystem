package com.petgenius.v2.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.petgenius.v2.domain.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure Firebase Authentication Service
 * Implements proper authentication patterns with security best practices
 */
@Singleton
class FirebaseAuthService @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    
    /**
     * Current user state as Flow for reactive updates
     */
    val currentUserFlow: Flow<FirebaseUser?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        
        awaitClose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }
    
    /**
     * Get current user synchronously
     */
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    
    /**
     * Check if user is authenticated
     */
    val isUserAuthenticated: Boolean
        get() = firebaseAuth.currentUser != null
    
    /**
     * Register new user with email and password
     */
    suspend fun registerUser(
        email: String,
        password: String,
        displayName: String
    ): Result<User> {
        return try {
            // Create user account
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(
                Exception("Failed to create user account")
            )
            
            // Update user profile with display name
            val profileUpdates = userProfileChangeRequest {
                this.displayName = displayName
            }
            firebaseUser.updateProfile(profileUpdates).await()
            
            // Send email verification
            firebaseUser.sendEmailVerification().await()
            
            // Convert to domain user model
            val user = User(
                id = firebaseUser.uid,
                username = displayName,
                email = email,
                isTermsAccepted = false,
                authToken = firebaseUser.getIdToken(false).await().token ?: "",
                isEmailVerified = firebaseUser.isEmailVerified
            )
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign in user with email and password
     */
    suspend fun signInUser(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(
                Exception("Authentication failed")
            )
            
            // Get fresh token
            val token = firebaseUser.getIdToken(false).await().token ?: ""
            
            val user = User(
                id = firebaseUser.uid,
                username = firebaseUser.displayName ?: "Usuario",
                email = firebaseUser.email ?: email,
                isTermsAccepted = true, // Will be checked from Firestore
                authToken = token,
                isEmailVerified = firebaseUser.isEmailVerified
            )
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sign out current user
     */
    suspend fun signOut(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update user password
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(
                Exception("User not authenticated")
            )
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Refresh current user token
     */
    suspend fun refreshToken(): Result<String> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(
                Exception("User not authenticated")
            )
            val tokenResult = user.getIdToken(true).await()
            val token = tokenResult.token ?: return Result.failure(
                Exception("Failed to get token")
            )
            Result.success(token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete user account
     */
    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(
                Exception("User not authenticated")
            )
            user.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Re-authenticate user before sensitive operations
     */
    suspend fun reauthenticate(email: String, password: String): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(
                Exception("User not authenticated")
            )
            
            val credential = com.google.firebase.auth.EmailAuthProvider
                .getCredential(email, password)
            
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send email verification
     */
    suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(
                Exception("User not authenticated")
            )
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}