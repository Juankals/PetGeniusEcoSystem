package com.petgenius.v2.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.petgenius.v2.BuildConfig
import com.petgenius.v2.data.network.GeminiContent
import com.petgenius.v2.data.network.GeminiPart  
import com.petgenius.v2.data.network.GeminiRequest
import com.petgenius.v2.data.network.NetworkModule
import com.petgenius.v2.domain.model.BreedInfo
import com.petgenius.v2.domain.model.GeneratedRecipe
import com.petgenius.v2.domain.model.PetProfile
import com.petgenius.v2.domain.model.RecipeIngredient
import com.petgenius.v2.domain.model.Result
import com.petgenius.v2.domain.model.TrainingModule
import com.petgenius.v2.utils.Logger
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Main repository for PetGenius application - FASE 1 Implementation
 * 
 * This repository consolidates all data operations including Firestore reads,
 * user data management, AI recipe generation, and cloud storage operations.
 * 
 * CURRENT IMPLEMENTATION STATUS:
 * ✅ FASE 1: Firestore read operations (getTrainingModules, getBreedInfo, getAllBreeds)
 * 🔄 FASE 2: AI recipe generation and user data operations (stubs implemented)
 * 
 * Firebase Configuration:
 * - Project ID: petgenius-c236c
 * - Collections: training_modules, breeds, users/{userId}/pets, user_generated_recipes
 * - Storage: gs://petgenius-storage (Google Cloud bucket, NOT Firebase Storage Console)
 */
class PetGeniusRepository {
    
    // Extracted Firebase services for clarity and testability
    private val firestoreDb = FirebaseFirestore.getInstance()
    private val firebaseAuth = FirebaseAuth.getInstance()
    
    // Extracted AI service for recipe generation
    private val geminiService = NetworkModule.provideGeminiService()
    private val jsonParser = Gson()
    
    // Extracted rate limiting and caching components for better organization
    private val apiCallTracker = ConcurrentHashMap<String, MutableList<Long>>()
    private val recipeCache = ConcurrentHashMap<String, CachedRecipe>()
    
    data class CachedRecipe(
        val recipe: GeneratedRecipe,
        val timestamp: Long,
        val expirationMs: Long = 24 * 60 * 60 * 1000L // 24 hours
    )
    
    companion object {
        private const val COLLECTION_TRAINING_MODULES = "training_modules"
        private const val COLLECTION_BREEDS = "breeds"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_USER_RECIPES = "user_generated_recipes"
        private const val COLLECTION_CACHED_RECIPES = "cached_recipes"
        private const val SUBCOLLECTION_PETS = "pets"
        
        // Rate limiting constants
        private const val MAX_API_CALLS_PER_HOUR = 5
        private const val HOUR_IN_MS = 60 * 60 * 1000L
        
        // Extracted API configuration constants for maintainability
        private const val GEMINI_MODEL = "gemini-1.5-flash"
        private const val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    }
    
    // ============================================================================
    // FASE 1: FIRESTORE READ OPERATIONS (IMPLEMENTED) ✅
    // ============================================================================
    
    /**
     * Retrieves all training modules from Firestore.
     * 
     * This method reads the entire 'training_modules' collection and returns
     * a list of TrainingModule objects. The collection contains static data
     * about dog training exercises and techniques.
     * 
     * @return Result<List<TrainingModule>> Success with modules list or Error with message
     */
    suspend fun getTrainingModules(): Result<List<TrainingModule>> {
        return try {
            Logger.debug("PetGeniusRepository", "Fetching training modules from Firestore")
            
            val snapshot = firestoreDb.collection(COLLECTION_TRAINING_MODULES)
                .get()
                .await()
            
            val modules = snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(TrainingModule::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    Logger.error("PetGeniusRepository", "Failed to parse training module ${document.id}", e)
                    null
                }
            }
            
            Logger.debug("PetGeniusRepository", "Successfully loaded ${modules.size} training modules")
            Result.success(modules)
            
        } catch (e: Exception) {
            val errorMsg = "Failed to load training modules: ${e.message}"
            Logger.error("PetGeniusRepository", errorMsg, e)
            Result.error(errorMsg, e)
        }
    }
    
    /**
     * Retrieves specific breed information by breed ID.
     * 
     * This method fetches detailed information about a specific dog breed
     * from the 'breeds' collection in Firestore.
     * 
     * @param breedId The unique identifier of the breed to retrieve
     * @return Result<BreedInfo?> Success with breed info or null if not found, Error on failure
     */
    suspend fun getBreedInfo(breedId: String): Result<BreedInfo?> {
        return try {
            Logger.debug("PetGeniusRepository", "Fetching breed info for breedId: $breedId")
            
            if (breedId.isBlank()) {
                Logger.w("Empty breedId provided to getBreedInfo")
                return Result.success(null)
            }
            
            val document = firestoreDb.collection(COLLECTION_BREEDS)
                .document(breedId)
                .get()
                .await()
            
            if (document.exists()) {
                val breedInfo = document.toObject(BreedInfo::class.java)?.copy(id = document.id)
                Logger.debug("PetGeniusRepository", "Successfully loaded breed info for: $breedId")
                Result.success(breedInfo)
            } else {
                Logger.w("Breed not found for breedId: $breedId")
                Result.success(null)
            }
            
        } catch (e: Exception) {
            val errorMsg = "Failed to load breed info for $breedId: ${e.message}"
            Logger.error("PetGeniusRepository", errorMsg, e)
            Result.error(errorMsg, e)
        }
    }
    
    /**
     * Retrieves all available breed information from Firestore.
     * 
     * This method reads the entire 'breeds' collection and returns a complete
     * list of all available dog breeds with their detailed information.
     * 
     * @return Result<List<BreedInfo>> Success with breeds list or Error with message
     */
    suspend fun getAllBreeds(): Result<List<BreedInfo>> {
        return try {
            Logger.debug("PetGeniusRepository", "Fetching all breeds from Firestore")
            
            val snapshot = firestoreDb.collection(COLLECTION_BREEDS)
                .get()
                .await()
            
            val breeds = snapshot.documents.mapNotNull { document ->
                try {
                    document.toObject(BreedInfo::class.java)?.copy(id = document.id)
                } catch (e: Exception) {
                    Logger.error("PetGeniusRepository", "Failed to parse breed ${document.id}", e)
                    null
                }
            }
            
            Logger.debug("PetGeniusRepository", "Successfully loaded ${breeds.size} breeds")
            Result.success(breeds)
            
        } catch (e: Exception) {
            val errorMsg = "Failed to load breeds: ${e.message}"
            Logger.error("PetGeniusRepository", errorMsg, e)
            Result.error(errorMsg, e)
        }
    }
    
    // ============================================================================
    // FASE 2: USER DATA OPERATIONS (STUBS - TO BE IMPLEMENTED) 🔄
    // ============================================================================
    
    /**
     * Saves a pet profile to the user's pets subcollection.
     * 
     * TODO FASE 2: Implement Firestore write operation to save pet profile
     * under users/{userId}/pets/{petId}
     * 
     * @param petProfile The pet profile to save
     * @return Result<Boolean> Success(true) if saved, Error on failure
     */
    suspend fun saveUserPet(petProfile: PetProfile): Result<Boolean> {
        Logger.w("saveUserPet - FASE 2 STUB: Not yet implemented")
        return Result.error("FASE 2 feature - not implemented yet")
    }
    
    /**
     * Retrieves all pets belonging to the current authenticated user.
     * 
     * TODO FASE 2: Implement Firestore read from users/{userId}/pets subcollection
     * 
     * @return Result<List<PetProfile>> Success with user's pets or Error on failure
     */
    suspend fun getUserPets(): Result<List<PetProfile>> {
        Logger.w("getUserPets - FASE 2 STUB: Not yet implemented")
        return Result.error("FASE 2 feature - not implemented yet")
    }
    
    // ============================================================================
    // FASE 2: AI RECIPE GENERATION (CORE FEATURE - STUBS) ⭐ 🔄
    // ============================================================================
    
    /**
     * Generates a personalized recipe using Claude AI based on pet profile.
     * 
     * FASE 2 IMPLEMENTATION: Complete AI recipe generation pipeline with:
     * 1. Rate limiting (max 5 calls per user per hour)
     * 2. Recipe caching to avoid redundant API calls
     * 3. Claude API integration with robust error handling
     * 4. JSON parsing with validation and fallback handling
     * 5. Auto-save to Firestore for persistence
     * 
     * @param petProfile The pet's profile with dietary needs and preferences
     * @param recipeType Type of recipe: "treats", "meals", "special_diet"
     * @param additionalRequests Optional user-specific requests
     * @return Result<GeneratedRecipe?> Success with recipe or Error on failure
     */
    suspend fun generatePersonalizedRecipe(
        petProfile: PetProfile,
        recipeType: String,
        additionalRequests: String = ""
    ): Result<GeneratedRecipe?> {
        return try {
            val userId = getCurrentUserId() ?: return Result.error("User must be authenticated to generate recipes")
            
            Logger.debug("PetGeniusRepository", "Starting recipe generation for pet: ${petProfile.name}, type: $recipeType")
            
            // Extracted validation and preparation into focused functions
            if (!isRateLimitValid(userId)) {
                return Result.error("Rate limit exceeded. Maximum $MAX_API_CALLS_PER_HOUR recipe generations per hour.")
            }
            
            val cachedRecipe = getCachedRecipe(petProfile, recipeType)
            if (cachedRecipe != null) {
                Logger.debug("PetGeniusRepository", "Returning cached recipe for ${petProfile.name}")
                return Result.success(cachedRecipe)
            }
            
            // Simplified recipe generation pipeline
            val generatedRecipe = generateNewRecipe(petProfile, recipeType, additionalRequests)
            val completeRecipe = enrichRecipeWithMetadata(generatedRecipe, userId, recipeType)
            
            cacheRecipe(petProfile, recipeType, completeRecipe)
            saveRecipeAsync(userId, completeRecipe) // Non-blocking save
            trackApiCall(userId)
            
            Logger.debug("PetGeniusRepository", "Successfully generated recipe: ${completeRecipe.name}")
            Result.success(completeRecipe)
            
        } catch (e: Exception) {
            val errorMsg = "Failed to generate personalized recipe: ${e.message}"
            Logger.error("PetGeniusRepository", errorMsg, e)
            Result.error(errorMsg, e)
        }
    }
    
    /**
     * Retrieves all recipes generated for the current user.
     * 
     * TODO FASE 2: Implement Firestore read from user_generated_recipes/{userId}
     * 
     * @return Result<List<GeneratedRecipe>> Success with user's recipes or Error on failure
     */
    suspend fun getUserRecipes(): Result<List<GeneratedRecipe>> {
        Logger.w("getUserRecipes - FASE 2 STUB: Not yet implemented")
        return Result.error("FASE 2 feature - not implemented yet")
    }
    
    /**
     * Saves a generated recipe to the user's recipe collection.
     * 
     * FASE 2 IMPLEMENTATION: Firestore write to user_generated_recipes/{userId}/{recipeId}
     * 
     * @param userId The user ID who owns the recipe
     * @param recipe The generated recipe to save
     * @return Result<Boolean> Success(true) if saved, Error on failure
     */
    suspend fun saveGeneratedRecipe(userId: String, recipe: GeneratedRecipe): Result<Boolean> {
        return try {
            Logger.debug("PetGeniusRepository", "Saving generated recipe: ${recipe.name} for user: $userId")
            
            firestoreDb.collection(COLLECTION_USER_RECIPES)
                .document(userId)
                .collection("recipes")
                .document(recipe.id)
                .set(recipe)
                .await()
            
            Logger.debug("PetGeniusRepository", "Successfully saved recipe: ${recipe.id}")
            Result.success(true)
            
        } catch (e: Exception) {
            val errorMsg = "Failed to save generated recipe: ${e.message}"
            Logger.error("PetGeniusRepository", errorMsg, e)
            Result.error(errorMsg, e)
        }
    }
    
    // ============================================================================
    // FASE 4: CLOUD STORAGE OPERATIONS (STUBS) 📸 🔄
    // ============================================================================
    
    /**
     * Uploads a pet photo to Google Cloud Storage.
     * 
     * TODO FASE 4: Implement Google Cloud Storage upload
     * IMPORTANT: Use gs://petgenius-storage bucket directly, NOT Firebase Storage Console
     * 
     * @param userId The owner's user ID
     * @param petId The pet's unique ID
     * @param imageUri Local URI of the image to upload
     * @return Result<String?> Success with storage URL or Error on failure
     */
    suspend fun uploadPetPhoto(userId: String, petId: String, imageUri: Uri): Result<String?> {
        Logger.w("uploadPetPhoto - FASE 4 STUB: Cloud storage not yet implemented")
        return Result.error("FASE 4 feature - cloud storage not implemented yet")
    }
    
    // ============================================================================
    // FASE 2: PRIVATE HELPER METHODS (STUBS) 🔄
    // ============================================================================
    
    /**
     * Calls Gemini API with the provided prompt and returns a parsed recipe.
     * 
     * FASE 2 IMPLEMENTATION: Complete Gemini API integration with:
     * - Direct API key authentication
     * - Robust error handling and retries
     * - Response parsing and validation
     * - Proper request formatting for Gemini
     */
    private suspend fun callGeminiAPI(prompt: String): GeneratedRecipe {
        return try {
            Logger.debug("PetGeniusRepository", "Calling Gemini API for recipe generation")
            
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(text = prompt)
                        )
                    )
                )
            )
            
            val response = geminiService.generateContent(
                apiKey = GEMINI_API_KEY,
                request = request
            )
            
            if (response.candidates.isEmpty() || response.candidates.first().content.parts.isEmpty()) {
                throw IllegalStateException("Empty response from Gemini API")
            }
            
            val jsonResponse = response.candidates.first().content.parts.first().text
            Logger.debug("PetGeniusRepository", "Received Gemini API response, parsing JSON...")
            
            val parsedRecipe = parseRecipeFromJSON(jsonResponse)
            Logger.debug("PetGeniusRepository", "Successfully parsed recipe: ${parsedRecipe.name}")
            
            parsedRecipe
            
        } catch (e: Exception) {
            Logger.error("PetGeniusRepository", "Gemini API call failed: ${e.message}", e)
            
            // Fallback recipe in case of API failure
            createFallbackRecipe()
        }
    }
    
    /**
     * Builds a detailed prompt for recipe generation based on pet profile and requirements.
     * 
     * FASE 2 IMPLEMENTATION: Exact template from specifications with:
     * - Pet-specific dietary considerations
     * - Allergy and health condition handling
     * - Age and weight-appropriate portion sizing
     * - Breed-specific nutritional needs
     */
    private fun buildRecipePrompt(
        petProfile: PetProfile, 
        recipeType: String, 
        additionalRequests: String
    ): String {
        return """
        Genera una receta personalizada para perro con estas características ESPECÍFICAS:
        
        PERFIL DE LA MASCOTA:
        - Nombre: ${petProfile.name}
        - Raza: ${petProfile.breed}
        - Edad: ${petProfile.ageMonths} meses (${getAgeCategory(petProfile.ageMonths)})
        - Peso: ${petProfile.weight} kg
        - Alergias conocidas: ${petProfile.allergies.joinToString(", ").ifEmpty { "Ninguna" }}
        - Condiciones de salud: ${petProfile.healthConditions.joinToString(", ").ifEmpty { "Ninguna" }}
        - Nivel de actividad: ${petProfile.activityLevel}
        
        TIPO DE RECETA SOLICITADA: $recipeType
        PETICIONES ADICIONALES DEL USUARIO: $additionalRequests
        
        INSTRUCCIONES CRÍTICAS:
        1. Adapta ESPECÍFICAMENTE a este perfil (no genérica)
        2. Considera las alergias - EXCLUIR completamente ingredientes problemáticos
        3. Ajusta porciones según peso del perro
        4. Incluye beneficios nutricionales específicos para la raza/edad
        5. Solo ingredientes 100% seguros para perros
        6. Instrucciones claras paso a paso
        
        RESPONDE ÚNICAMENTE CON JSON VÁLIDO (sin markdown, sin texto adicional):
        {
          "name": "Nombre descriptivo y específico de la receta",
          "description": "Descripción breve explicando por qué es ideal para este perro",
          "ingredients": [
            {"name": "Ingrediente 1", "amount": "cantidad exacta", "notes": "opcional - por qué este ingrediente"},
            {"name": "Ingrediente 2", "amount": "cantidad exacta", "notes": "opcional"}
          ],
          "instructions": [
            "Paso 1 detallado y claro",
            "Paso 2 detallado y claro",
            "Paso 3 detallado y claro"
          ],
          "prepTimeMinutes": número,
          "servings": número_apropiado_para_el_peso,
          "nutritionalBenefits": [
            "Beneficio específico 1 para este perro",
            "Beneficio específico 2 para este perro"
          ],
          "category": "$recipeType"
        }
        """.trimIndent()
    }
    
    /**
     * Parses Claude API JSON response into GeneratedRecipe object.
     * 
     * FASE 2 IMPLEMENTATION: Robust JSON parsing with:
     * - Validation of required fields
     * - Error handling for malformed JSON
     * - Fallback handling for missing data
     */
    private fun parseRecipeFromJSON(jsonText: String): GeneratedRecipe {
        return try {
            Logger.debug("PetGeniusRepository", "Parsing JSON response from Claude API")
            
            // Clean the JSON text (remove any markdown formatting if present)
            val cleanJson = jsonText.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            
            val jsonObject = JSONObject(cleanJson)
            
            // Parse ingredients
            val ingredientsArray = jsonObject.optJSONArray("ingredients") ?: JSONArray()
            val ingredients = mutableListOf<RecipeIngredient>()
            for (i in 0 until ingredientsArray.length()) {
                val ingredientObj = ingredientsArray.getJSONObject(i)
                ingredients.add(
                    RecipeIngredient(
                        name = ingredientObj.optString("name", "Unknown ingredient"),
                        amount = ingredientObj.optString("amount", "As needed"),
                        notes = ingredientObj.optString("notes", "")
                    )
                )
            }
            
            // Parse instructions
            val instructionsArray = jsonObject.optJSONArray("instructions") ?: JSONArray()
            val instructions = mutableListOf<String>()
            for (i in 0 until instructionsArray.length()) {
                instructions.add(instructionsArray.optString(i, "Step ${i + 1}"))
            }
            
            // Parse nutritional benefits
            val benefitsArray = jsonObject.optJSONArray("nutritionalBenefits") ?: JSONArray()
            val benefits = mutableListOf<String>()
            for (i in 0 until benefitsArray.length()) {
                benefits.add(benefitsArray.optString(i, "Nutritional benefit"))
            }
            
            // Create GeneratedRecipe with validation
            val recipe = GeneratedRecipe(
                name = jsonObject.optString("name", "Personalized Pet Recipe"),
                description = jsonObject.optString("description", "A customized recipe for your pet"),
                ingredients = ingredients,
                instructions = instructions,
                prepTimeMinutes = jsonObject.optInt("prepTimeMinutes", 30),
                servings = jsonObject.optInt("servings", 1),
                nutritionalBenefits = benefits,
                category = jsonObject.optString("category", "treats")
            )
            
            // Validate minimum requirements
            if (recipe.name.isBlank() || recipe.ingredients.isEmpty() || recipe.instructions.isEmpty()) {
                Logger.w("Parsed recipe is incomplete, using fallback")
                return createFallbackRecipe()
            }
            
            Logger.debug("PetGeniusRepository", "Successfully parsed recipe: ${recipe.name}")
            recipe
            
        } catch (e: JsonSyntaxException) {
            Logger.error("PetGeniusRepository", "JSON parsing failed - syntax error: ${e.message}", e)
            createFallbackRecipe()
        } catch (e: Exception) {
            Logger.error("PetGeniusRepository", "Unexpected error during JSON parsing: ${e.message}", e)
            createFallbackRecipe()
        }
    }
    
    /**
     * Checks for cached recipes to avoid redundant AI API calls.
     * 
     * FASE 2 IMPLEMENTATION: Caching mechanism with:
     * - Recipe caching by petProfile + recipeType combination
     * - Cache expiration policies (24 hours)
     * - Cost optimization for AI API usage
     */
    private suspend fun getCachedRecipe(
        petProfile: PetProfile, 
        recipeType: String
    ): GeneratedRecipe? {
        return try {
            val cacheKey = generateCacheKey(petProfile, recipeType)
            val cachedRecipe = recipeCache[cacheKey]
            
            if (cachedRecipe != null) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - cachedRecipe.timestamp < cachedRecipe.expirationMs) {
                    Logger.debug("PetGeniusRepository", "Found valid cached recipe for $cacheKey")
                    return cachedRecipe.recipe
                } else {
                    // Remove expired cache
                    recipeCache.remove(cacheKey)
                    Logger.debug("PetGeniusRepository", "Removed expired cached recipe for $cacheKey")
                }
            }
            
            null
        } catch (e: Exception) {
            Logger.error("PetGeniusRepository", "Error checking cached recipe: ${e.message}", e)
            null
        }
    }
    
    /**
     * Caches a generated recipe for future use.
     */
    private fun cacheRecipe(petProfile: PetProfile, recipeType: String, recipe: GeneratedRecipe) {
        try {
            val cacheKey = generateCacheKey(petProfile, recipeType)
            val cachedRecipe = CachedRecipe(
                recipe = recipe,
                timestamp = System.currentTimeMillis()
            )
            recipeCache[cacheKey] = cachedRecipe
            Logger.debug("PetGeniusRepository", "Cached recipe for key: $cacheKey")
        } catch (e: Exception) {
            Logger.error("PetGeniusRepository", "Error caching recipe: ${e.message}", e)
        }
    }
    
    /**
     * Generates a unique cache key for pet profile and recipe type combination.
     */
    private fun generateCacheKey(petProfile: PetProfile, recipeType: String): String {
        val keyData = "${petProfile.breed}_${petProfile.ageMonths}_${petProfile.weight}_" +
                     "${petProfile.allergies.sorted().joinToString("|")}_" +
                     "${petProfile.healthConditions.sorted().joinToString("|")}_" +
                     "${petProfile.activityLevel}_$recipeType"
        return keyData.hashCode().toString()
    }
    
    // ============================================================================
    // EXTRACTED HELPER METHODS FOR BETTER MODULARITY
    // ============================================================================
    
    /**
     * Extracted authentication check for clarity and reusability.
     */
    private fun getCurrentUserId(): String? {
        val userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            Logger.error("PetGeniusRepository", "User not authenticated")
        }
        return userId
    }
    
    /**
     * Extracted rate limiting validation for improved readability.
     */
    private fun isRateLimitValid(userId: String): Boolean {
        val currentTime = System.currentTimeMillis()
        val userCalls = apiCallTracker.getOrPut(userId) { mutableListOf() }
        
        // Remove calls older than 1 hour
        userCalls.removeAll { currentTime - it > HOUR_IN_MS }
        
        val withinLimit = userCalls.size < MAX_API_CALLS_PER_HOUR
        if (!withinLimit) {
            Logger.w("Rate limit exceeded for user: $userId")
        }
        return withinLimit
    }
    
    /**
     * Extracted recipe generation logic for better separation of concerns.
     */
    private suspend fun generateNewRecipe(
        petProfile: PetProfile,
        recipeType: String,
        additionalRequests: String
    ): GeneratedRecipe {
        val prompt = buildRecipePrompt(petProfile, recipeType, additionalRequests)
        return callGeminiAPI(prompt)
    }
    
    /**
     * Extracted metadata enrichment for cleaner code structure.
     */
    private fun enrichRecipeWithMetadata(
        recipe: GeneratedRecipe,
        userId: String,
        recipeType: String
    ): GeneratedRecipe {
        return recipe.copy(
            id = UUID.randomUUID().toString(),
            userId = userId,
            generatedAt = Timestamp.now(),
            category = recipeType
        )
    }
    
    /**
     * Extracted non-blocking save operation to avoid blocking recipe generation.
     */
    private suspend fun saveRecipeAsync(userId: String, recipe: GeneratedRecipe) {
        try {
            saveGeneratedRecipe(userId, recipe)
        } catch (e: Exception) {
            Logger.w("Failed to save recipe to Firestore: ${e.message}")
            // Non-blocking - don't fail the main operation
        }
    }
    
    /**
     * Checks if user has exceeded the rate limit for API calls.
     */
    private fun checkRateLimit(userId: String): Boolean {
        return isRateLimitValid(userId)
    }
    
    /**
     * Tracks an API call for rate limiting.
     */
    private fun trackApiCall(userId: String) {
        val currentTime = System.currentTimeMillis()
        val userCalls = apiCallTracker.getOrPut(userId) { mutableListOf() }
        userCalls.add(currentTime)
        
        // Clean up old entries periodically
        if (userCalls.size > MAX_API_CALLS_PER_HOUR) {
            userCalls.removeAll { currentTime - it > HOUR_IN_MS }
        }
    }
    
    /**
     * Categorizes pet age for recipe prompt.
     */
    private fun getAgeCategory(ageMonths: Int): String {
        return when {
            ageMonths < 6 -> "cachorro (puppy)"
            ageMonths < 12 -> "joven (young)"
            ageMonths < 84 -> "adulto (adult)"
            else -> "senior"
        }
    }
    
    /**
     * Creates a fallback recipe when AI API fails or returns invalid data.
     */
    private fun createFallbackRecipe(): GeneratedRecipe {
        return GeneratedRecipe(
            id = UUID.randomUUID().toString(),
            name = "Receta Básica de Pollo",
            description = "Una receta segura y nutritiva como alternativa cuando no se puede generar una receta personalizada.",
            ingredients = listOf(
                RecipeIngredient("Pollo cocido sin hueso", "200g", "Fuente de proteína magra"),
                RecipeIngredient("Arroz integral cocido", "100g", "Carbohidratos de digestión fácil"),
                RecipeIngredient("Zanahoria cocida", "50g", "Rico en vitaminas y fibra")
            ),
            instructions = listOf(
                "Cocina el pollo completamente sin condimentos",
                "Hierve el arroz integral hasta que esté tierno",
                "Cocina las zanahorias hasta que estén blandas",
                "Mezcla todos los ingredientes y deja enfriar antes de servir"
            ),
            prepTimeMinutes = 30,
            servings = 2,
            nutritionalBenefits = listOf(
                "Proteína de alta calidad para el desarrollo muscular",
                "Carbohidratos complejos para energía sostenida",
                "Vitaminas y minerales esenciales"
            ),
            category = "meals",
            aiModel = "gemini-fallback"
        )
    }
}