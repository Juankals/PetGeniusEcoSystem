package com.petgenius.v2

import org.junit.runner.RunWith
import org.junit.runners.Suite

/**
 * Test Suite for PetGenius Android Application
 * 
 * This test suite organizes all unit tests by category to provide comprehensive
 * pre-compilation validation and error detection.
 * 
 * Test Categories:
 * 1. Build Configuration Tests - Validate gradle and build setup
 * 2. Core Application Tests - Application class and activity tests
 * 3. Network Layer Tests - API integration and network module tests
 * 4. Data Layer Tests - Repository and data model tests
 * 5. Firebase Integration Tests - External dependency mocking tests
 * 
 * Usage:
 * Run this test suite to validate the entire application build process
 * and detect potential compilation/runtime issues before deployment.
 * 
 * Command to run:
 * ./gradlew test
 * 
 * For specific test category:
 * ./gradlew testDebugUnitTest --tests "com.petgenius.v2.TestSuite"
 */
@RunWith(Suite::class)
@Suite.SuiteClasses(
    // Build Configuration and Validation Tests
    BuildConfigurationTest::class,
    BuildValidationTest::class,
    
    // Core Application Tests  
    PetGeniusApplicationTest::class,
    com.petgenius.v2.ui.MainActivityTest::class,
    
    // Network Layer Tests
    com.petgenius.v2.data.network.GeminiServiceTest::class,
    com.petgenius.v2.data.network.GeminiModelsTest::class,
    com.petgenius.v2.data.network.NetworkModuleTest::class,
    
    // Data Layer Tests
    com.petgenius.v2.data.repository.PetGeniusRepositoryTest::class,
    com.petgenius.v2.data.repository.PetGeniusRepositoryAITest::class,
    
    // External Dependencies Mock Tests
    com.petgenius.v2.data.firebase.FirebaseMockTest::class
)
class TestSuite