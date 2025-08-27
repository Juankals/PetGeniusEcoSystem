# PetGenius Android Testing Strategy

## Overview
This comprehensive test suite validates the PetGenius Android application build process and detects potential pre-compilation issues. The tests are designed to catch errors before they cause runtime crashes or deployment failures.

## Test Structure

### 1. Unit Tests (`src/test/java/`)

#### Build Configuration Tests
- **`BuildConfigurationTest.kt`** - Validates BuildConfig generation, API keys, and build variants
- **`BuildValidationTest.kt`** - Comprehensive build validation and error detection

#### Core Application Tests
- **`PetGeniusApplicationTest.kt`** - Application class startup and initialization validation
- **`MainActivity/MainActivityTest.kt`** - Activity lifecycle and Compose integration tests

#### Network Layer Tests
- **`GeminiServiceTest.kt`** - Gemini API service interface validation
- **`GeminiModelsTest.kt`** - API data models serialization/deserialization tests
- **`NetworkModuleTest.kt`** - Network dependency injection and configuration tests

#### Data Layer Tests
- **`PetGeniusRepositoryTest.kt`** - Firebase Firestore operations (existing)
- **`PetGeniusRepositoryAITest.kt`** - AI recipe generation with error scenarios
- **`FirebaseMockTest.kt`** - Firebase external dependencies mocking tests

#### Test Suite Organization
- **`TestSuite.kt`** - JUnit test suite runner for organized test execution

### 2. Integration Tests (`src/androidTest/java/`)

#### API Integration Tests
- **`GeminiServiceIntegrationTest.kt`** - End-to-end Gemini API integration testing
- **`SmokeTestSuite.kt`** - Critical application startup and component smoke tests

## Test Categories

### 🏗️ Build Process Validation
Tests that ensure the build system is correctly configured:
- Gradle build configuration
- Dependency resolution
- BuildConfig field generation
- ProGuard/R8 compatibility
- Resource compilation
- Annotation processing

### 🚀 Application Startup Tests
Tests that validate app initialization:
- Application class instantiation
- Activity lifecycle management
- Compose UI system initialization
- Theme and styling setup
- Edge-to-edge display configuration

### 🌐 Network Integration Tests
Tests that validate API and network functionality:
- Gemini API service configuration
- HTTP client setup and error handling
- JSON serialization/deserialization
- Request/response validation
- Network timeout and error scenarios

### 🔥 Firebase Integration Tests
Tests that validate Firebase services:
- Firestore read operations
- Authentication service setup
- Task-based async operations
- Firebase SDK configuration
- Mock Firebase responses

### 🤖 AI Recipe Generation Tests
Tests that validate the core AI functionality:
- Gemini API integration
- Recipe generation prompts
- JSON parsing and validation
- Rate limiting and caching
- Error handling and fallback recipes
- Authentication and user context

### 🧪 Smoke Tests
High-level tests that validate critical paths:
- App launches without crashes
- Core services are accessible
- Memory usage is reasonable
- Configuration changes are handled
- Permission setup is correct

## Running Tests

### All Unit Tests
```bash
./gradlew test
```

### All Integration Tests
```bash
./gradlew connectedAndroidTest
```

### Specific Test Class
```bash
./gradlew testDebugUnitTest --tests "com.petgenius.v2.BuildValidationTest"
```

### Test Suite
```bash
./gradlew testDebugUnitTest --tests "com.petgenius.v2.TestSuite"
```

### Smoke Tests Only
```bash
./gradlew connectedDebugAndroidTest --tests "com.petgenius.v2.SmokeTestSuite"
```

## Test Dependencies

The tests require these dependencies (already configured in `build.gradle.kts`):

```kotlin
// Unit Testing
testImplementation("junit:junit:4.13.2")
testImplementation("org.mockito:mockito-core:5.1.1")
testImplementation("org.mockito:mockito-inline:5.1.1")
testImplementation("org.mockito.kotlin:mockito-kotlin:4.1.0")
testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
testImplementation("androidx.arch.core:core-testing:2.2.0")
testImplementation("com.google.truth:truth:1.1.4")

// Android Instrumentation Testing
androidTestImplementation("androidx.test.ext:junit:1.1.5")
androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
androidTestImplementation("androidx.test.runner:runner:1.5.2")
androidTestImplementation("androidx.test.rules:rules:1.5.0")
androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
androidTestImplementation("com.google.truth:truth:1.1.4")
```

## Key Test Patterns

### 1. Error Detection Tests
```kotlin
@Test
fun `test catches configuration errors early`() {
    try {
        // Test critical configuration
        val config = SomeConfiguration.load()
        assertThat(config).isNotNull()
    } catch (e: Exception) {
        throw AssertionError("Configuration error detected: ${e.message}", e)
    }
}
```

### 2. Mock External Dependencies
```kotlin
@Mock
private lateinit var mockFirestore: FirebaseFirestore

@Test
fun `test with mocked Firebase`() {
    whenever(mockFirestore.collection(any())).thenReturn(mockCollection)
    // Test logic with mocked dependencies
}
```

### 3. Async Operation Testing
```kotlin
@Test
fun `test async operations`() = runTest {
    val result = repository.performAsyncOperation()
    assertThat(result.isSuccess()).isTrue()
}
```

### 4. Build Validation Pattern
```kotlin
@Test
fun `validate critical class is loadable`() {
    try {
        val clazz = Class.forName("com.petgenius.v2.CriticalClass")
        assertThat(clazz).isNotNull()
    } catch (e: ClassNotFoundException) {
        throw AssertionError("Critical class not found in build", e)
    }
}
```

## Continuous Integration

For CI/CD pipelines, run tests in this order:

1. **Build Validation Tests** - Quick validation of build configuration
2. **Unit Tests** - Fast validation of individual components
3. **Integration Tests** - Slower but comprehensive end-to-end validation
4. **Smoke Tests** - Final validation of critical paths

```bash
# CI/CD Test Sequence
./gradlew testDebugUnitTest --tests "com.petgenius.v2.BuildValidationTest"
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest --tests "com.petgenius.v2.SmokeTestSuite"
```

## Test Coverage

The test suite provides coverage for:
- ✅ Build configuration validation
- ✅ Application startup and lifecycle
- ✅ Network API integration
- ✅ Firebase service integration
- ✅ AI recipe generation functionality
- ✅ Error handling and edge cases
- ✅ External dependency mocking
- ✅ Performance and memory validation

## Troubleshooting Common Issues

### ClassNotFoundException
- Check that all dependencies are properly declared in `build.gradle.kts`
- Verify package names match directory structure
- Ensure ProGuard rules don't exclude required classes

### Mock Setup Issues
- Verify Mockito and MockitoJUnitRunner are configured
- Check that mocked objects are properly initialized in `@Before` setup
- Ensure mock behaviors are defined before test execution

### Async Test Failures
- Use `runTest` for coroutine testing
- Properly handle Firebase Task objects with `Tasks.forResult()`
- Set appropriate timeouts for async operations

### Build Configuration Errors
- Verify `google-services.json` is in the correct location
- Check that API keys are properly configured in BuildConfig
- Ensure all required plugins are applied in build script

## Additional Notes

- Tests are designed to run without requiring actual Firebase or network connections
- All external dependencies are mocked to ensure tests are fast and reliable
- The test suite focuses on pre-compilation error detection rather than functional testing
- Tests validate the build process itself, not just application functionality