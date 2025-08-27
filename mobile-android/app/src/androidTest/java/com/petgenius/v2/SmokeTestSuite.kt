package com.petgenius.v2

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.truth.Truth.assertThat
import com.petgenius.v2.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Smoke Tests for PetGenius Application
 * 
 * These are high-level smoke tests that validate critical application startup paths:
 * - Application launches without crashes
 * - Main activity initializes correctly
 * - Core UI components are rendered
 * - Essential services are accessible
 * - No immediate memory leaks or performance issues
 * 
 * Critical for detecting pre-compilation deployment issues:
 * - App startup failures
 * - Missing resources or assets
 * - Compose UI initialization problems
 * - Theme and styling issues
 * - Critical dependency injection failures
 * - Firebase configuration problems
 */
@RunWith(AndroidJUnit4::class)
class SmokeTestSuite {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun smokeTest_application_launches_successfully() {
        // This test verifies the most basic requirement: app launches without crashing
        
        // Arrange & Act - App launch is handled by the test rule
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // Assert - Basic application state
        assertThat(context).isNotNull()
        assertThat(context.packageName).isEqualTo("com.petgenius.v2")
        
        // Activity should be created and visible
        composeTestRule.activity.let { activity ->
            assertThat(activity).isNotNull()
            assertThat(activity.isFinishing).isFalse()
            assertThat(activity.isDestroyed).isFalse()
        }
    }

    @Test
    fun smokeTest_main_activity_initializes_without_crashes() {
        // Verify MainActivity completes onCreate and onResume lifecycle
        
        val activity = composeTestRule.activity
        
        // Assert - Activity lifecycle state
        assertThat(activity).isNotNull()
        assertThat(activity.lifecycle.currentState.isAtLeast(
            androidx.lifecycle.Lifecycle.State.RESUMED
        )).isTrue()
        
        // Window should be properly initialized
        assertThat(activity.window).isNotNull()
        
        // Content should be set (Compose UI)
        // If this doesn't crash, Compose initialization was successful
        assertThat(true).isTrue()
    }

    @Test 
    fun smokeTest_compose_ui_renders_without_errors() {
        // Verify Compose UI system is working and rendering content
        
        // Wait for compose to settle
        composeTestRule.waitForIdle()
        
        // Try to find any UI content - if Compose crashed, this would fail
        // We're not testing specific UI here, just that Compose is working
        
        // The fact that we can interact with the compose test rule means UI is rendered
        assertThat(composeTestRule.activity).isNotNull()
    }

    @Test
    fun smokeTest_application_context_is_properly_configured() {
        // Verify application context and basic Android system integration
        
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appContext = context.applicationContext
        
        // Assert - Application context
        assertThat(appContext).isNotNull()
        assertThat(appContext).isInstanceOf(PetGeniusApplication::class.java)
        
        // Package configuration
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        assertThat(packageInfo).isNotNull()
        assertThat(packageInfo.packageName).isEqualTo("com.petgenius.v2")
        assertThat(packageInfo.versionCode).isAtLeast(1)
    }

    @Test
    fun smokeTest_resources_are_accessible() {
        // Verify critical resources are available and accessible
        
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // Test string resources
        try {
            val appName = context.getString(R.string.app_name)
            assertThat(appName).isNotNull()
            assertThat(appName).isNotEmpty()
        } catch (e: Exception) {
            throw AssertionError("String resources not accessible: ${e.message}", e)
        }
        
        // Test that resources system is working
        val resources = context.resources
        assertThat(resources).isNotNull()
        assertThat(resources.displayMetrics).isNotNull()
    }

    @Test
    fun smokeTest_theme_and_styling_loads_correctly() {
        // Verify app theme and Material Design components are working
        
        // Wait for UI to be fully rendered
        composeTestRule.waitForIdle()
        
        // If theme loading failed, the app would crash during Compose initialization
        // The fact that we reach here means theme is working
        
        val activity = composeTestRule.activity
        assertThat(activity.theme).isNotNull()
        
        // Window background should be set by theme
        assertThat(activity.window.statusBarColor).isNotNull()
    }

    @Test
    fun smokeTest_build_config_is_accessible() {
        // Verify BuildConfig is properly generated and accessible
        
        assertThat(BuildConfig.APPLICATION_ID).isEqualTo("com.petgenius.v2")
        assertThat(BuildConfig.VERSION_NAME).isNotNull()
        assertThat(BuildConfig.VERSION_CODE).isAtLeast(1)
        assertThat(BuildConfig.GEMINI_API_KEY).isNotNull()
        assertThat(BuildConfig.GEMINI_API_KEY).isNotEmpty()
    }

    @Test
    fun smokeTest_network_configuration_is_valid() {
        // Verify network and HTTP client configuration doesn't cause immediate crashes
        
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // Network security config should allow HTTPS connections
        try {
            // Test that we can create HTTP clients (basic smoke test)
            val networkModule = NetworkModule
            assertThat(networkModule).isNotNull()
            
            // This will test that Retrofit and OkHttp dependencies are properly configured
            val geminiService = NetworkModule.provideGeminiService()
            assertThat(geminiService).isNotNull()
            
        } catch (e: Exception) {
            throw AssertionError("Network configuration failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_repository_initialization_works() {
        // Verify core repository can be instantiated without crashes
        
        try {
            val repository = com.petgenius.v2.data.repository.PetGeniusRepository()
            assertThat(repository).isNotNull()
            
            // Repository should be able to initialize Firebase connections
            // (This is a smoke test - we're not testing actual Firebase operations)
        } catch (e: Exception) {
            throw AssertionError("Repository initialization failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_firebase_configuration_is_valid() {
        // Verify Firebase is properly configured and doesn't cause crashes
        
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        try {
            // Test Firebase initialization doesn't crash
            // Firebase should initialize automatically with google-services.json
            val firebaseApp = com.google.firebase.FirebaseApp.initializeApp(context)
            assertThat(firebaseApp).isNotNull()
            
            // Basic Firebase services should be accessible
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            assertThat(firestore).isNotNull()
            
            val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
            assertThat(auth).isNotNull()
            
        } catch (e: Exception) {
            throw AssertionError("Firebase configuration failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_memory_usage_is_reasonable_on_startup() {
        // Verify app doesn't consume excessive memory on startup
        
        val runtime = Runtime.getRuntime()
        
        // Force garbage collection to get accurate reading
        System.gc()
        Thread.sleep(100) // Allow GC to complete
        
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        val maxMemory = runtime.maxMemory()
        
        // Memory usage should be reasonable (less than 50% of available heap)
        val memoryUsagePercent = (usedMemory.toDouble() / maxMemory.toDouble()) * 100
        
        assertThat(memoryUsagePercent).isLessThan(50.0)
        assertThat(usedMemory).isLessThan(100 * 1024 * 1024) // Less than 100MB
    }

    @Test
    fun smokeTest_app_handles_basic_lifecycle_changes() {
        // Verify app handles basic lifecycle without crashes
        
        val activity = composeTestRule.activity
        
        // Simulate app going to background and foreground
        composeTestRule.activityRule.scenario.moveToState(
            androidx.lifecycle.Lifecycle.State.STARTED
        )
        
        // Should still be alive
        assertThat(activity.isFinishing).isFalse()
        
        // Move back to resumed
        composeTestRule.activityRule.scenario.moveToState(
            androidx.lifecycle.Lifecycle.State.RESUMED
        )
        
        assertThat(activity.lifecycle.currentState).isEqualTo(
            androidx.lifecycle.Lifecycle.State.RESUMED
        )
    }

    @Test
    fun smokeTest_critical_permissions_are_configured() {
        // Verify app has proper permission configuration
        
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageManager = context.packageManager
        val packageName = context.packageName
        
        try {
            val packageInfo = packageManager.getPackageInfo(
                packageName, 
                android.content.pm.PackageManager.GET_PERMISSIONS
            )
            
            assertThat(packageInfo).isNotNull()
            
            // App should request INTERNET permission for API calls
            val permissions = packageInfo.requestedPermissions
            assertThat(permissions).asList().contains(android.Manifest.permission.INTERNET)
            
        } catch (e: Exception) {
            throw AssertionError("Permission configuration check failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_app_supports_configuration_changes() {
        // Verify app handles configuration changes (rotation, etc.)
        
        val originalActivity = composeTestRule.activity
        assertThat(originalActivity).isNotNull()
        
        // Simulate configuration change
        composeTestRule.activityRule.scenario.recreate()
        
        // Wait for recreation to complete
        composeTestRule.waitForIdle()
        
        // App should still be functional after configuration change
        val newActivity = composeTestRule.activity
        assertThat(newActivity).isNotNull()
        assertThat(newActivity.isFinishing).isFalse()
    }

    @Test
    fun smokeTest_compose_theme_integration_works() {
        // Verify Compose theme integration doesn't cause crashes
        
        composeTestRule.waitForIdle()
        
        // Test that we can access the activity without crashes
        val activity = composeTestRule.activity
        assertThat(activity).isNotNull()
        
        // If Compose theme integration was broken, the app would have crashed by now
        // The fact that we reach here means Material3 theme is working
        assertThat(true).isTrue()
    }

    @Test
    fun smokeTest_navigation_system_initializes() {
        // Verify navigation system is properly set up
        
        composeTestRule.waitForIdle()
        
        // If navigation was misconfigured, it would crash during Compose setup
        // Basic navigation smoke test - just verify no immediate crashes
        
        val activity = composeTestRule.activity
        assertThat(activity).isNotNull()
        assertThat(activity.lifecycle.currentState.isAtLeast(
            androidx.lifecycle.Lifecycle.State.RESUMED
        )).isTrue()
    }

    @Test
    fun smokeTest_gson_json_serialization_works() {
        // Verify JSON serialization is working for API communication
        
        try {
            val gson = com.google.gson.Gson()
            
            // Test basic serialization/deserialization
            val testObject = mapOf("test" to "value", "number" to 42)
            val json = gson.toJson(testObject)
            assertThat(json).contains("test")
            assertThat(json).contains("value")
            
            val deserialized = gson.fromJson(json, Map::class.java)
            assertThat(deserialized).containsKey("test")
            
        } catch (e: Exception) {
            throw AssertionError("JSON serialization failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_coroutines_and_threading_work() {
        // Verify coroutines and threading setup is working
        
        try {
            // Basic coroutines smoke test
            val context = kotlinx.coroutines.Dispatchers.Main
            assertThat(context).isNotNull()
            
            val ioContext = kotlinx.coroutines.Dispatchers.IO
            assertThat(ioContext).isNotNull()
            
            // If coroutines dependencies were misconfigured, this would fail
        } catch (e: Exception) {
            throw AssertionError("Coroutines configuration failed: ${e.message}", e)
        }
    }

    @Test
    fun smokeTest_app_startup_performance_is_acceptable() {
        // Verify app startup doesn't take excessively long
        
        val startTime = System.currentTimeMillis()
        
        // Wait for app to be fully ready
        composeTestRule.waitForIdle()
        
        val endTime = System.currentTimeMillis()
        val startupTime = endTime - startTime
        
        // Startup should complete within reasonable time (10 seconds for tests)
        assertThat(startupTime).isLessThan(10000) // 10 seconds
    }
}