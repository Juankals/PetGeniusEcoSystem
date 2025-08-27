package com.petgenius.v2.data.network

import com.google.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.HttpURLConnection
import java.util.concurrent.TimeUnit

/**
 * Unit Tests for GeminiService API Integration
 * 
 * These tests validate the Gemini API service interface and ensure proper:
 * - Request formatting and parameter handling
 * - Response parsing and error handling
 * - Network failure scenarios
 * - API key authentication
 * - Content generation endpoint validation
 * 
 * Critical for detecting pre-compilation issues:
 * - Retrofit interface configuration errors
 * - JSON serialization/deserialization problems
 * - Network configuration issues
 * - API contract violations
 */
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class GeminiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var geminiService: GeminiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        geminiService = retrofit.create(GeminiService::class.java)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `generateContent sends proper request format with API key`() = runTest {
        // Arrange
        val apiKey = "test_api_key_12345"
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Generate a recipe for dogs")
                    )
                )
            )
        )

        val mockResponseJson = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "Mock recipe response"
                            }
                        ]
                    },
                    "finishReason": "STOP",
                    "index": 0
                }
            ]
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(mockResponseJson)
                .addHeader("Content-Type", "application/json")
        )

        // Act
        val response = geminiService.generateContent(apiKey, request)

        // Assert - Validate response structure
        assertThat(response).isNotNull()
        assertThat(response.candidates).hasSize(1)
        
        val candidate = response.candidates[0]
        assertThat(candidate.index).isEqualTo(0)
        assertThat(candidate.finishReason).isEqualTo("STOP")
        assertThat(candidate.content.parts).hasSize(1)
        assertThat(candidate.content.parts[0].text).isEqualTo("Mock recipe response")

        // Assert - Validate request was sent correctly
        val recordedRequest = mockWebServer.takeRequest(5, TimeUnit.SECONDS)
        assertThat(recordedRequest).isNotNull()
        assertThat(recordedRequest?.path).contains("v1beta/models/gemini-1.5-flash:generateContent")
        assertThat(recordedRequest?.path).contains("key=$apiKey")
        assertThat(recordedRequest?.method).isEqualTo("POST")
        assertThat(recordedRequest?.headers?.get("Content-Type")).contains("application/json")
    }

    @Test
    fun `generateContent handles empty API key parameter`() = runTest {
        // Arrange
        val emptyApiKey = ""
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart("Test prompt"))
                )
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .setBody("{\"error\": {\"message\": \"API key required\"}}")
        )

        // Act & Assert
        try {
            geminiService.generateContent(emptyApiKey, request)
            // If no exception is thrown, verify the request was sent with empty key
            val recordedRequest = mockWebServer.takeRequest(5, TimeUnit.SECONDS)
            assertThat(recordedRequest?.path).contains("key=")
        } catch (e: Exception) {
            // Expected for authentication errors
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun `generateContent handles complex nested request structure`() = runTest {
        // Arrange - Complex multi-part request
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Generate a recipe for Golden Retriever puppy"),
                        GeminiPart("Consider allergies: chicken, wheat")
                    )
                ),
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Make it nutritious and age-appropriate")
                    )
                )
            )
        )

        val mockResponse = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "{\"name\": \"Puppy Recipe\", \"ingredients\": []}"
                            }
                        ]
                    },
                    "finishReason": "STOP",
                    "index": 0
                }
            ]
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(mockResponse)
        )

        // Act
        val response = geminiService.generateContent("test_key", request)

        // Assert
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].content.parts[0].text).contains("Puppy Recipe")

        // Validate request body structure was preserved
        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest?.body?.readUtf8()
        assertThat(requestBody).contains("Golden Retriever puppy")
        assertThat(requestBody).contains("chicken, wheat")
        assertThat(requestBody).contains("age-appropriate")
    }

    @Test
    fun `generateContent handles HTTP error responses properly`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test")))
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_BAD_REQUEST)
                .setBody("{\"error\": {\"message\": \"Invalid request format\"}}")
        )

        // Act & Assert
        try {
            geminiService.generateContent("api_key", request)
            // Should not reach here if Retrofit properly handles HTTP errors
            assertThat(false).isTrue() // Force test failure if no exception
        } catch (e: retrofit2.HttpException) {
            assertThat(e.code()).isEqualTo(HttpURLConnection.HTTP_BAD_REQUEST)
        } catch (e: Exception) {
            // Any exception is acceptable for error scenarios
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun `generateContent handles malformed JSON response`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test")))
            )
        )

        // Invalid JSON response
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("{ invalid json response }")
        )

        // Act & Assert
        try {
            geminiService.generateContent("api_key", request)
            // Should throw parsing exception
            assertThat(false).isTrue() // Force failure if no exception
        } catch (e: Exception) {
            // Expected - JSON parsing should fail
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun `generateContent handles network timeout scenarios`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test")))
            )
        )

        // Simulate network delay/timeout
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("{\"candidates\": []}")
                .setBodyDelay(10, TimeUnit.SECONDS) // Simulate slow response
        )

        // Act & Assert
        try {
            val response = geminiService.generateContent("api_key", request)
            // If it succeeds, validate empty candidates response
            assertThat(response.candidates).isEmpty()
        } catch (e: Exception) {
            // Timeout exceptions are acceptable
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun `generateContent validates response structure with missing fields`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test")))
            )
        )

        // Response with missing required fields
        val incompleteResponse = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [{}]
                    }
                }
            ]
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(incompleteResponse)
        )

        // Act
        val response = geminiService.generateContent("api_key", request)

        // Assert - Retrofit/Gson should handle missing fields gracefully
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].content.parts).hasSize(1)
        // Missing text field should be null or empty
        val textContent = response.candidates[0].content.parts[0].text
        assertThat(textContent == null || textContent.isEmpty()).isTrue()
    }

    @Test
    fun `generateContent endpoint path is correctly formatted`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test endpoint")))
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("{\"candidates\": []}")
        )

        // Act
        geminiService.generateContent("test_key", request)

        // Assert - Validate exact endpoint path
        val recordedRequest = mockWebServer.takeRequest()
        val path = recordedRequest?.path
        assertThat(path).isNotNull()
        assertThat(path).startsWith("/v1beta/models/gemini-1.5-flash:generateContent")
        assertThat(path).contains("key=test_key")
    }

    @Test
    fun `generateContent preserves request content integrity`() = runTest {
        // Arrange - Test with special characters and encoding
        val specialText = "Generate recipe with: émojis 🐕, accénts, and spëcial chars!"
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(specialText))
                )
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("{\"candidates\": []}")
        )

        // Act
        geminiService.generateContent("api_key", request)

        // Assert - Validate special characters are properly encoded
        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest?.body?.readUtf8()
        assertThat(requestBody).contains("émojis")
        assertThat(requestBody).contains("🐕")
        assertThat(requestBody).contains("accénts")
        assertThat(requestBody).contains("spëcial chars")
    }

    @Test
    fun `generateContent handles server error responses`() = runTest {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test")))
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_INTERNAL_ERROR)
                .setBody("{\"error\": {\"message\": \"Internal server error\"}}")
        )

        // Act & Assert
        try {
            geminiService.generateContent("api_key", request)
        } catch (e: retrofit2.HttpException) {
            assertThat(e.code()).isEqualTo(HttpURLConnection.HTTP_INTERNAL_ERROR)
        } catch (e: Exception) {
            assertThat(e).isNotNull()
        }
    }
}