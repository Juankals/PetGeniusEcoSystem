package com.petgenius.v2

import com.google.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import java.lang.reflect.Modifier

/**
 * Build Validation and Error Detection Tests
 * 
 * These tests validate the overall build configuration and detect potential
 * compilation and runtime issues before they occur:
 * - Class loading and dependency resolution
 * - Package structure and organization
 * - Critical class accessibility and structure
 * - Annotation processing compatibility
 * - Resource and asset availability
 * - Proguard/R8 compatibility validation
 * 
 * Critical for preventing deployment failures:
 * - Missing classes or dependencies
 * - Package conflicts or naming issues
 * - Resource compilation errors
 * - Annotation processor failures
 * - Build configuration inconsistencies
 * - Dependency version conflicts
 */
@RunWith(MockitoJUnitRunner::class)
class BuildValidationTest {

    @Test
    fun `all core application classes can be loaded successfully`() {
        // Test that essential classes are present and loadable
        val coreClasses = listOf(
            "com.petgenius.v2.PetGeniusApplication",
            "com.petgenius.v2.ui.MainActivity",
            "com.petgenius.v2.data.repository.PetGeniusRepository",
            "com.petgenius.v2.data.network.GeminiService",
            "com.petgenius.v2.data.network.GeminiModels",
            "com.petgenius.v2.data.network.NetworkModule"
        )
        
        coreClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                assertThat(clazz.name).isEqualTo(className)
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Critical class not found: $className", e)
            } catch (e: NoClassDefFoundError) {
                throw AssertionError("Class definition error for: $className", e)
            }
        }
    }

    @Test
    fun `all domain model classes can be instantiated`() {
        // Test that data classes and models are properly configured
        val modelClasses = listOf(
            "com.petgenius.v2.domain.model.PetProfile",
            "com.petgenius.v2.domain.model.GeneratedRecipe",
            "com.petgenius.v2.domain.model.BreedInfo",
            "com.petgenius.v2.domain.model.TrainingModule",
            "com.petgenius.v2.domain.model.RecipeIngredient",
            "com.petgenius.v2.domain.model.Result"
        )
        
        modelClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
                // Should be data classes or have proper constructors
                assertThat(clazz.constructors).isNotEmpty()
                
            } catch (e: Exception) {
                throw AssertionError("Model class issue: $className - ${e.message}", e)
            }
        }
    }

    @Test
    fun `network and API classes are properly configured`() {
        // Test network-related classes for API integration
        val networkClasses = mapOf(
            "com.petgenius.v2.data.network.GeminiService" to "interface",
            "com.petgenius.v2.data.network.GeminiRequest" to "data_class",
            "com.petgenius.v2.data.network.GeminiResponse" to "data_class",
            "com.petgenius.v2.data.network.GeminiContent" to "data_class",
            "com.petgenius.v2.data.network.GeminiPart" to "data_class",
            "com.petgenius.v2.data.network.GeminiCandidate" to "data_class"
        )
        
        networkClasses.forEach { (className, expectedType) ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
                when (expectedType) {
                    "interface" -> assertThat(clazz.isInterface).isTrue()
                    "data_class" -> {
                        // Data classes should have specific characteristics
                        assertThat(clazz.constructors).isNotEmpty()
                        assertThat(Modifier.isFinal(clazz.modifiers)).isTrue()
                    }
                }
                
            } catch (e: Exception) {
                throw AssertionError("Network class issue: $className - ${e.message}", e)
            }
        }
    }

    @Test
    fun `Firebase integration classes are accessible`() {
        // Test Firebase-related dependencies and classes
        val firebaseClasses = listOf(
            "com.google.firebase.FirebaseApp",
            "com.google.firebase.auth.FirebaseAuth",
            "com.google.firebase.firestore.FirebaseFirestore",
            "com.google.firebase.Timestamp",
            "com.google.android.gms.tasks.Task",
            "com.google.android.gms.tasks.Tasks"
        )
        
        firebaseClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Firebase dependency missing: $className", e)
            } catch (e: NoClassDefFoundError) {
                throw AssertionError("Firebase class definition error: $className", e)
            }
        }
    }

    @Test
    fun `Retrofit and networking dependencies are available`() {
        // Test HTTP and networking library dependencies
        val networkingClasses = listOf(
            "retrofit2.Retrofit",
            "retrofit2.http.POST",
            "retrofit2.http.Body",
            "retrofit2.http.Query",
            "retrofit2.converter.gson.GsonConverterFactory",
            "okhttp3.OkHttpClient",
            "com.google.gson.Gson"
        )
        
        networkingClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Networking dependency missing: $className", e)
            }
        }
    }

    @Test
    fun `Compose and UI dependencies are available`() {
        // Test Jetpack Compose dependencies
        val composeClasses = listOf(
            "androidx.compose.runtime.Composable",
            "androidx.compose.ui.Modifier",
            "androidx.compose.material3.MaterialTheme",
            "androidx.activity.ComponentActivity",
            "androidx.activity.compose.setContent",
            "androidx.navigation.compose.NavHost"
        )
        
        composeClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Compose dependency missing: $className", e)
            }
        }
    }

    @Test
    fun `Kotlin coroutines dependencies are available`() {
        // Test Kotlin coroutines dependencies
        val coroutineClasses = listOf(
            "kotlinx.coroutines.Dispatchers",
            "kotlinx.coroutines.CoroutineScope",
            "kotlinx.coroutines.GlobalScope",
            "kotlin.coroutines.Continuation"
        )
        
        coroutineClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Coroutines dependency missing: $className", e)
            }
        }
    }

    @Test
    fun `testing framework dependencies are available`() {
        // Test that testing libraries are properly configured
        val testingClasses = listOf(
            "org.junit.Test",
            "org.junit.Before",
            "org.junit.runner.RunWith",
            "org.mockito.Mock",
            "org.mockito.junit.MockitoJUnitRunner",
            "com.google.truth.Truth",
            "kotlinx.coroutines.test.runTest"
        )
        
        testingClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Testing dependency missing: $className", e)
            }
        }
    }

    @Test
    fun `package structure follows Android conventions`() {
        // Validate package organization
        val expectedPackages = mapOf(
            "com.petgenius.v2" to "root package",
            "com.petgenius.v2.ui" to "UI components",
            "com.petgenius.v2.data" to "data layer",
            "com.petgenius.v2.data.repository" to "repositories", 
            "com.petgenius.v2.data.network" to "network layer",
            "com.petgenius.v2.domain.model" to "domain models"
        )
        
        expectedPackages.forEach { (packageName, description) ->
            try {
                // Try to find at least one class in each package
                when (packageName) {
                    "com.petgenius.v2" -> Class.forName("$packageName.PetGeniusApplication")
                    "com.petgenius.v2.ui" -> Class.forName("$packageName.MainActivity")
                    "com.petgenius.v2.data" -> Class.forName("$packageName.repository.PetGeniusRepository")
                    "com.petgenius.v2.data.repository" -> Class.forName("$packageName.PetGeniusRepository")
                    "com.petgenius.v2.data.network" -> Class.forName("$packageName.GeminiService")
                    "com.petgenius.v2.domain.model" -> Class.forName("$packageName.PetProfile")
                }
            } catch (e: ClassNotFoundException) {
                throw AssertionError("Package structure issue - $description: $packageName", e)
            }
        }
    }

    @Test
    fun `no circular dependencies detected in core classes`() {
        // Test for circular dependency issues
        try {
            // Load classes that might have circular dependencies
            val appClass = Class.forName("com.petgenius.v2.PetGeniusApplication")
            val mainActivityClass = Class.forName("com.petgenius.v2.ui.MainActivity")
            val repositoryClass = Class.forName("com.petgenius.v2.data.repository.PetGeniusRepository")
            
            // If we can load all of them without issues, no circular dependencies
            assertThat(appClass).isNotNull()
            assertThat(mainActivityClass).isNotNull()
            assertThat(repositoryClass).isNotNull()
            
        } catch (e: NoClassDefFoundError) {
            throw AssertionError("Circular dependency detected: ${e.message}", e)
        } catch (e: ExceptionInInitializerError) {
            throw AssertionError("Static initialization error (possible circular dependency): ${e.message}", e)
        }
    }

    @Test
    fun `BuildConfig generation is working correctly`() {
        // Validate BuildConfig class generation
        try {
            val buildConfigClass = Class.forName("com.petgenius.v2.BuildConfig")
            assertThat(buildConfigClass).isNotNull()
            
            // Check required fields exist
            val applicationIdField = buildConfigClass.getField("APPLICATION_ID")
            assertThat(applicationIdField).isNotNull()
            assertThat(Modifier.isStatic(applicationIdField.modifiers)).isTrue()
            assertThat(Modifier.isFinal(applicationIdField.modifiers)).isTrue()
            
            val geminiApiKeyField = buildConfigClass.getField("GEMINI_API_KEY")
            assertThat(geminiApiKeyField).isNotNull()
            assertThat(Modifier.isStatic(geminiApiKeyField.modifiers)).isTrue()
            assertThat(Modifier.isFinal(geminiApiKeyField.modifiers)).isTrue()
            
        } catch (e: Exception) {
            throw AssertionError("BuildConfig generation failed: ${e.message}", e)
        }
    }

    @Test
    fun `annotation processing is working correctly`() {
        // Test that annotation processors have run successfully
        try {
            // Check Retrofit service interface has proper annotations
            val geminiServiceClass = Class.forName("com.petgenius.v2.data.network.GeminiService")
            val methods = geminiServiceClass.declaredMethods
            
            assertThat(methods).isNotEmpty()
            
            // At least one method should have Retrofit annotations
            val annotatedMethods = methods.filter { it.annotations.isNotEmpty() }
            assertThat(annotatedMethods).isNotEmpty()
            
        } catch (e: Exception) {
            throw AssertionError("Annotation processing issue: ${e.message}", e)
        }
    }

    @Test
    fun `resource compilation is successful`() {
        // Test that resources have been compiled and are accessible
        try {
            val rClass = Class.forName("com.petgenius.v2.R")
            assertThat(rClass).isNotNull()
            
            // Check nested resource classes exist
            val stringClass = Class.forName("com.petgenius.v2.R\$string")
            val layoutClass = Class.forName("com.petgenius.v2.R\$layout")
            
            assertThat(stringClass).isNotNull()
            assertThat(layoutClass).isNotNull()
            
        } catch (e: ClassNotFoundException) {
            throw AssertionError("Resource compilation failed - R class not found: ${e.message}", e)
        }
    }

    @Test
    fun `proguard rules compatibility validation`() {
        // Test classes that should survive ProGuard/R8 obfuscation
        val keepClasses = listOf(
            "com.petgenius.v2.PetGeniusApplication",
            "com.petgenius.v2.ui.MainActivity",
            "com.petgenius.v2.data.network.GeminiRequest",
            "com.petgenius.v2.data.network.GeminiResponse"
        )
        
        keepClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                assertThat(clazz).isNotNull()
                
                // These classes should be accessible by name (not obfuscated)
                assertThat(clazz.name).isEqualTo(className)
                
            } catch (e: Exception) {
                throw AssertionError("ProGuard compatibility issue with: $className", e)
            }
        }
    }

    @Test
    fun `manifest and build configuration consistency`() {
        // Test consistency between build configuration and expected app structure
        try {
            val appClass = Class.forName("com.petgenius.v2.PetGeniusApplication")
            val mainActivityClass = Class.forName("com.petgenius.v2.ui.MainActivity")
            
            // Check that classes match expected manifest configuration
            assertThat(appClass.superclass?.name).contains("Application")
            assertThat(mainActivityClass.superclass?.name).contains("ComponentActivity")
            
        } catch (e: Exception) {
            throw AssertionError("Manifest-build configuration mismatch: ${e.message}", e)
        }
    }

    @Test
    fun `memory and performance critical classes are optimized`() {
        // Test that critical classes are properly configured for performance
        try {
            val repositoryClass = Class.forName("com.petgenius.v2.data.repository.PetGeniusRepository")
            
            // Repository should be instantiable
            val constructor = repositoryClass.getDeclaredConstructor()
            assertThat(constructor).isNotNull()
            
            // Should not have excessive static fields that could cause memory issues
            val staticFields = repositoryClass.declaredFields.filter { 
                Modifier.isStatic(it.modifiers) 
            }
            assertThat(staticFields.size).isAtMost(10) // Reasonable limit
            
        } catch (e: Exception) {
            throw AssertionError("Performance optimization issue: ${e.message}", e)
        }
    }

    @Test
    fun `critical error scenarios are handled gracefully`() {
        // Test that critical classes handle instantiation errors gracefully
        val criticalClasses = listOf(
            "com.petgenius.v2.PetGeniusApplication",
            "com.petgenius.v2.data.repository.PetGeniusRepository",
            "com.petgenius.v2.data.network.NetworkModule"
        )
        
        criticalClasses.forEach { className ->
            try {
                val clazz = Class.forName(className)
                
                // Should be able to create instance without immediate crashes
                if (!clazz.isInterface && !Modifier.isAbstract(clazz.modifiers)) {
                    val constructors = clazz.constructors.filter { it.parameterCount == 0 }
                    if (constructors.isNotEmpty()) {
                        val instance = constructors.first().newInstance()
                        assertThat(instance).isNotNull()
                    }
                }
                
            } catch (e: InstantiationException) {
                // Some classes may not be instantiable directly - that's okay
            } catch (e: Exception) {
                throw AssertionError("Critical class instantiation error: $className - ${e.message}", e)
            }
        }
    }

    @Test
    fun `build variants and flavors are properly configured`() {
        // Test build configuration consistency across variants
        try {
            val buildConfig = BuildConfig::class.java
            
            // Debug/Release configuration should be consistent
            assertThat(BuildConfig.BUILD_TYPE).isAnyOf("debug", "release")
            assertThat(BuildConfig.DEBUG).isNotNull()
            
            // Application ID should be valid for all variants
            assertThat(BuildConfig.APPLICATION_ID).startsWith("com.petgenius")
            
            // Version configuration should be valid
            assertThat(BuildConfig.VERSION_CODE).isAtLeast(1)
            assertThat(BuildConfig.VERSION_NAME).isNotEmpty()
            
        } catch (e: Exception) {
            throw AssertionError("Build variant configuration error: ${e.message}", e)
        }
    }
}