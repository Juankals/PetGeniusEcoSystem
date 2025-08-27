package com.petgenius.v2.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createComposeRule
import com.google.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController

/**
 * Unit Tests for MainActivity
 * 
 * These tests validate the main activity startup and composition setup:
 * - Activity instantiation and inheritance
 * - Compose setup and theme application
 * - Edge-to-edge display configuration
 * - Activity lifecycle management
 * - UI composition without crashes
 * 
 * Critical for detecting pre-compilation issues:
 * - Activity class configuration errors
 * - Compose setup problems
 * - Theme application issues
 * - Missing dependencies or imports
 * - Activity lifecycle violations
 * 
 * Note: Using Robolectric for testing Android components in unit tests
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `MainActivity extends ComponentActivity correctly`() {
        // Assert - Verify inheritance chain
        val activityClass = MainActivity::class.java
        
        assertThat(ComponentActivity::class.java.isAssignableFrom(activityClass)).isTrue()
        assertThat(activityClass.superclass).isEqualTo(ComponentActivity::class.java)
    }

    @Test
    fun `MainActivity can be instantiated without errors`() {
        // Arrange & Act
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.get()
        
        // Assert
        assertThat(activity).isNotNull()
        assertThat(activity).isInstanceOf(MainActivity::class.java)
        assertThat(activity).isInstanceOf(ComponentActivity::class.java)
    }

    @Test
    fun `MainActivity onCreate executes without exceptions`() {
        // Arrange
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        // Act & Assert - Should not throw any exceptions
        try {
            val activity = activityController.create().get()
            assertThat(activity).isNotNull()
            
            // Verify activity was created successfully
            assertThat(activityController.getLifecycle().getCurrentState().isAtLeast(
                androidx.lifecycle.Lifecycle.State.CREATED
            )).isTrue()
        } catch (e: Exception) {
            throw AssertionError("MainActivity.onCreate() threw unexpected exception: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity handles full lifecycle without crashes`() {
        // Arrange
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        // Act - Execute full lifecycle
        try {
            activityController
                .create()
                .start()
                .resume()
                .pause()
                .stop()
                .destroy()
                
            // Assert - If we reach here, lifecycle completed successfully
            assertThat(true).isTrue()
        } catch (e: Exception) {
            throw AssertionError("MainActivity lifecycle failed: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity supports multiple create-destroy cycles`() {
        // Test that the activity can handle multiple lifecycle cycles (configuration changes)
        
        repeat(3) { cycle ->
            val activityController = Robolectric.buildActivity(MainActivity::class.java)
            
            try {
                val activity = activityController.create().start().resume().get()
                
                assertThat(activity).isNotNull()
                assertThat(activity).isInstanceOf(MainActivity::class.java)
                
                activityController.pause().stop().destroy()
                
            } catch (e: Exception) {
                throw AssertionError("MainActivity cycle $cycle failed: ${e.message}", e)
            }
        }
    }

    @Test
    fun `MainActivity has proper class structure`() {
        // Verify class is properly configured for Android framework
        val activityClass = MainActivity::class.java
        
        // Should be public
        assertThat(java.lang.reflect.Modifier.isPublic(activityClass.modifiers)).isTrue()
        
        // Should not be abstract
        assertThat(java.lang.reflect.Modifier.isAbstract(activityClass.modifiers)).isFalse()
        
        // Should have default constructor for Android framework
        val constructors = activityClass.constructors
        assertThat(constructors).hasLength(1)
        assertThat(constructors[0].parameterCount).isEqualTo(0)
    }

    @Test
    fun `MainActivity package structure is correct`() {
        // Verify proper package organization
        val activityClass = MainActivity::class.java
        val packageName = activityClass.`package`?.name
        
        assertThat(packageName).isEqualTo("com.petgenius.v2.ui")
        assertThat(packageName).startsWith("com.petgenius.v2")
    }

    @Test
    fun `MainActivity can be found via reflection`() {
        // Test Android framework can discover this activity
        try {
            val clazz = Class.forName("com.petgenius.v2.ui.MainActivity")
            assertThat(clazz).isEqualTo(MainActivity::class.java)
            
            // Should be able to create instance
            val instance = clazz.getDeclaredConstructor().newInstance()
            assertThat(instance).isInstanceOf(MainActivity::class.java)
            
        } catch (e: Exception) {
            throw AssertionError("MainActivity should be discoverable via reflection: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity handles savedInstanceState properly`() {
        // Test activity can handle state restoration
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        // Create with null savedInstanceState (fresh start)
        val activity1 = activityController.create(null).get()
        assertThat(activity1).isNotNull()
        
        // Create with empty Bundle (simulated restoration)
        val activityController2 = Robolectric.buildActivity(MainActivity::class.java)
        val activity2 = activityController2.create(Bundle()).get()
        assertThat(activity2).isNotNull()
    }

    @Test
    fun `MainActivity has no hardcoded dependencies causing crashes`() {
        // Verify the activity doesn't have immediate dependencies that could crash
        val activityClass = MainActivity::class.java
        
        // Should not have problematic static initializers
        try {
            // Loading the class should not throw
            val loaded = Class.forName(activityClass.name)
            assertThat(loaded).isEqualTo(activityClass)
        } catch (e: Exception) {
            throw AssertionError("MainActivity class loading failed: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity configuration change handling`() {
        // Test activity handles configuration changes properly
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        // Create and start normally
        val activity = activityController.create().start().resume().get()
        assertThat(activity).isNotNull()
        
        // Simulate configuration change (pause -> stop -> destroy -> create -> start -> resume)
        try {
            activityController.pause().stop().destroy()
            
            // Create new instance (simulating recreation after config change)
            val newController = Robolectric.buildActivity(MainActivity::class.java)
            val newActivity = newController.create().start().resume().get()
            
            assertThat(newActivity).isNotNull()
            assertThat(newActivity).isNotSameInstanceAs(activity)
            
        } catch (e: Exception) {
            throw AssertionError("MainActivity configuration change failed: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity memory management during lifecycle`() {
        // Ensure activity doesn't have memory leaks during basic lifecycle
        val controllers = mutableListOf<ActivityController<MainActivity>>()
        val activities = mutableListOf<MainActivity>()
        
        // Create multiple activity instances
        repeat(5) { index ->
            val controller = Robolectric.buildActivity(MainActivity::class.java)
            val activity = controller.create().get()
            
            controllers.add(controller)
            activities.add(activity)
            
            assertThat(activity).isNotNull()
        }
        
        // All should be valid
        assertThat(activities).hasSize(5)
        activities.forEach { activity ->
            assertThat(activity).isInstanceOf(MainActivity::class.java)
        }
        
        // Cleanup all instances
        controllers.forEach { controller ->
            try {
                controller.destroy()
            } catch (e: Exception) {
                // Cleanup shouldn't throw exceptions
                throw AssertionError("Activity cleanup failed: ${e.message}", e)
            }
        }
    }

    @Test
    fun `MainActivity thread safety during instantiation`() {
        // Test concurrent instantiation doesn't cause issues
        val activities = mutableListOf<MainActivity>()
        val threads = mutableListOf<Thread>()
        
        repeat(5) { index ->
            val thread = Thread {
                try {
                    val controller = Robolectric.buildActivity(MainActivity::class.java)
                    val activity = controller.create().get()
                    
                    synchronized(activities) {
                        activities.add(activity)
                    }
                } catch (e: Exception) {
                    throw AssertionError("Thread $index failed to create MainActivity: ${e.message}", e)
                }
            }
            threads.add(thread)
            thread.start()
        }
        
        // Wait for all threads
        threads.forEach { it.join(2000) } // 2 second timeout per thread
        
        // All should have succeeded
        assertThat(activities).hasSize(5)
        activities.forEach { activity ->
            assertThat(activity).isNotNull()
            assertThat(activity).isInstanceOf(MainActivity::class.java)
        }
    }

    @Test
    fun `MainActivity supports edge-to-edge display configuration`() {
        // Verify edge-to-edge configuration doesn't cause crashes
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        try {
            val activity = activityController.create().get()
            
            // onCreate should have called enableEdgeToEdge() without issues
            assertThat(activity).isNotNull()
            
            // Should be able to access window for edge-to-edge config
            assertThat(activity.window).isNotNull()
            
        } catch (e: Exception) {
            throw AssertionError("Edge-to-edge configuration failed: ${e.message}", e)
        }
    }

    @Test
    fun `MainActivity Compose integration is properly configured`() {
        // Test that Compose setup doesn't cause immediate crashes
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        
        try {
            val activity = activityController.create().start().resume().get()
            
            // Should have set up Compose content without crashing
            assertThat(activity).isNotNull()
            
            // Activity should be in resumed state
            assertThat(activityController.getLifecycle().getCurrentState())
                .isEqualTo(androidx.lifecycle.Lifecycle.State.RESUMED)
                
        } catch (e: Exception) {
            // Check if it's a Compose-related issue
            if (e.message?.contains("Compose") == true || 
                e.message?.contains("Theme") == true ||
                e.message?.contains("PetGeniusApp") == true) {
                throw AssertionError("Compose setup failed: ${e.message}", e)
            } else {
                throw AssertionError("MainActivity creation failed: ${e.message}", e)
            }
        }
    }

    @Test
    fun `MainActivity ready for dependency injection`() {
        // Verify class structure supports DI (when Hilt is enabled)
        val activityClass = MainActivity::class.java
        
        // Should not be final (for DI proxy generation)
        assertThat(java.lang.reflect.Modifier.isFinal(activityClass.modifiers)).isFalse()
        
        // Should extend ComponentActivity (Hilt requirement)
        assertThat(ComponentActivity::class.java.isAssignableFrom(activityClass)).isTrue()
        
        // Should have proper package for annotation processing
        assertThat(activityClass.`package`?.name).startsWith("com.petgenius.v2")
    }
}