package com.petgenius.v2.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.snapshots
import com.google.firebase.firestore.ktx.toObject
import com.petgenius.v2.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
// import javax.inject.Inject  // TEMPORARILY DISABLED
// import javax.inject.Singleton  // TEMPORARILY DISABLED

/**
 * Secure Firestore Database Service
 * Manages data persistence with security rules and proper error handling
 */
// @Singleton  // TEMPORARILY DISABLED
class FirestoreService /* @Inject constructor(
    private val firestore: FirebaseFirestore
) */ {
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    
    companion object {
        // Collection names
        const val USERS_COLLECTION = "users"
        const val CHAT_MESSAGES_COLLECTION = "chat_messages"
        const val BREED_IDENTIFICATIONS_COLLECTION = "breed_identifications"
        const val TRAINING_MODULES_COLLECTION = "training_modules"
        const val RECIPES_COLLECTION = "recipes"
    }
    
    // MARK: - User Operations
    
    /**
     * Save or update user profile
     */
    suspend fun saveUserProfile(user: User): Result<Unit> {
        return try {
            val userDoc = firestore.collection(USERS_COLLECTION).document(user.id)
            userDoc.set(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user profile by ID
     */
    suspend fun getUserProfile(userId: String): Result<User?> {
        return try {
            val document = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            
            val user = document.toObject<User>()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update user terms acceptance
     */
    suspend fun updateTermsAcceptance(userId: String, accepted: Boolean): Result<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update("isTermsAccepted", accepted)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // MARK: - Chat Messages Operations
    
    /**
     * Save chat message to user's conversation history
     */
    suspend fun saveChatMessage(userId: String, message: ChatMessage): Result<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(CHAT_MESSAGES_COLLECTION)
                .add(message)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user's chat history as Flow for real-time updates
     */
    fun getChatMessages(userId: String): Flow<List<ChatMessage>> {
        return firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(CHAT_MESSAGES_COLLECTION)
            .orderBy("timestamp")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject<ChatMessage>()
                }
            }
    }
    
    /**
     * Clear user's chat history
     */
    suspend fun clearChatHistory(userId: String): Result<Unit> {
        return try {
            val batch = firestore.batch()
            val messagesRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(CHAT_MESSAGES_COLLECTION)
            
            val documents = messagesRef.get().await()
            documents.forEach { document ->
                batch.delete(document.reference)
            }
            
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // MARK: - Breed Identification Operations
    
    /**
     * Save breed identification result
     */
    suspend fun saveBreedIdentification(
        userId: String, 
        identification: BreedIdentification
    ): Result<String> {
        return try {
            val docRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection(BREED_IDENTIFICATIONS_COLLECTION)
                .add(identification)
                .await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user's breed identification history
     */
    fun getBreedIdentifications(userId: String): Flow<List<BreedIdentification>> {
        return firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(BREED_IDENTIFICATIONS_COLLECTION)
            .orderBy("timestamp")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject<BreedIdentification>()?.copy(id = doc.id)
                }
            }
    }
    
    // MARK: - Training Modules Operations
    
    /**
     * Get all available training modules
     */
    fun getTrainingModules(): Flow<List<TrainingModule>> {
        return firestore.collection(TRAINING_MODULES_COLLECTION)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject<TrainingModule>()?.copy(id = doc.id)
                }
            }
    }
    
    /**
     * Get specific training module
     */
    suspend fun getTrainingModule(moduleId: String): Result<TrainingModule?> {
        return try {
            val document = firestore.collection(TRAINING_MODULES_COLLECTION)
                .document(moduleId)
                .get()
                .await()
            
            val module = document.toObject<TrainingModule>()?.copy(id = document.id)
            Result.success(module)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Save user's training progress
     */
    suspend fun saveTrainingProgress(
        userId: String,
        moduleId: String,
        progress: Float
    ): Result<Unit> {
        return try {
            val progressData = mapOf(
                "moduleId" to moduleId,
                "progress" to progress,
                "lastUpdated" to System.currentTimeMillis()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("training_progress")
                .document(moduleId)
                .set(progressData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // MARK: - Recipe Operations
    
    /**
     * Get all available recipes
     */
    fun getRecipes(): Flow<List<Recipe>> {
        return firestore.collection(RECIPES_COLLECTION)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject<Recipe>()?.copy(id = doc.id)
                }
            }
    }
    
    /**
     * Get specific recipe
     */
    suspend fun getRecipe(recipeId: String): Result<Recipe?> {
        return try {
            val document = firestore.collection(RECIPES_COLLECTION)
                .document(recipeId)
                .get()
                .await()
            
            val recipe = document.toObject<Recipe>()?.copy(id = document.id)
            Result.success(recipe)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Save user's favorite recipes
     */
    suspend fun saveUserFavoriteRecipe(userId: String, recipeId: String): Result<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("favorite_recipes")
                .document(recipeId)
                .set(mapOf("recipeId" to recipeId, "addedAt" to System.currentTimeMillis()))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user's favorite recipes
     */
    fun getUserFavoriteRecipes(userId: String): Flow<List<String>> {
        return firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection("favorite_recipes")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.getString("recipeId")
                }
            }
    }
    
    // MARK: - General Operations
    
    /**
     * Delete user's all data (GDPR compliance)
     */
    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        return try {
            val batch = firestore.batch()
            
            // Delete user profile
            batch.delete(firestore.collection(USERS_COLLECTION).document(userId))
            
            // Delete subcollections (this is simplified - in production you'd need recursive delete)
            val subcollections = listOf(
                CHAT_MESSAGES_COLLECTION,
                BREED_IDENTIFICATIONS_COLLECTION,
                "training_progress",
                "favorite_recipes"
            )
            
            subcollections.forEach { collection ->
                val documents = firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection(collection)
                    .get()
                    .await()
                
                documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
            }
            
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}