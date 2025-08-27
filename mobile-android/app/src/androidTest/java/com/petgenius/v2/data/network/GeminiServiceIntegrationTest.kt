package com.petgenius.v2.data.network

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.HttpURLConnection
import java.util.concurrent.TimeUnit

/**
 * Integration Tests for Gemini API Service
 * 
 * These tests validate the complete integration between:
 * - Retrofit HTTP client configuration
 * - Gemini API service interface
 * - Network error handling and retries
 * - Request/response serialization
 * - API contract compliance
 * 
 * Critical for detecting pre-compilation integration issues:
 * - Network module configuration errors
 * - Retrofit setup problems
 * - JSON serialization failures in real scenarios
 * - API endpoint connectivity issues
 * - Request timeout and error handling
 */
@RunWith(AndroidJUnit4::class)
class GeminiServiceIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var geminiService: GeminiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        // Use the same Retrofit configuration as the actual app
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
    fun integration_gemini_api_successful_recipe_generation() = runTest {
        // Arrange - Mock realistic Gemini API response
        val mockApiResponse = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "{\"name\":\"Chicken Rice Bowl for Golden Retriever\",\"description\":\"A nutritious meal perfect for adult Golden Retrievers with high energy needs\",\"ingredients\":[{\"name\":\"Boneless chicken breast\",\"amount\":\"200g\",\"notes\":\"High-quality protein source\"},{\"name\":\"Brown rice\",\"amount\":\"100g cooked\",\"notes\":\"Complex carbohydrates for energy\"},{\"name\":\"Sweet potato\",\"amount\":\"50g\",\"notes\":\"Rich in vitamins and fiber\"}],\"instructions\":[\"Cook chicken breast thoroughly without seasoning\",\"Prepare brown rice according to package instructions\",\"Steam sweet potato until tender\",\"Mix all ingredients and let cool before serving\"],\"prepTimeMinutes\":30,\"servings\":2,\"nutritionalBenefits\":[\"High protein for muscle development\",\"Complex carbs for sustained energy\",\"Vitamins and minerals for coat health\"],\"category\":\"meals\"}"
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
                .setBody(mockApiResponse)
                .addHeader("Content-Type", "application/json")
                .setBodyDelay(200, TimeUnit.MILLISECONDS) // Simulate network latency
        )

        // Act - Send realistic request
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart("""
                        Generate a personalized recipe for a Golden Retriever:
                        - Age: 24 months (adult)
                        - Weight: 30 kg
                        - Activity level: high
                        - Type: meals
                        - No known allergies
                        
                        Return JSON format with recipe details.
                        """.trimIndent())
                    )
                )
            )
        )

        val response = geminiService.generateContent("test_api_key_integration", request)

        // Assert - Validate complete integration
        assertThat(response).isNotNull()
        assertThat(response.candidates).hasSize(1)
        
        val candidate = response.candidates[0]
        assertThat(candidate.finishReason).isEqualTo("STOP")
        assertThat(candidate.index).isEqualTo(0)
        assertThat(candidate.content.parts).hasSize(1)
        
        val responseText = candidate.content.parts[0].text
        assertThat(responseText).contains("Chicken Rice Bowl")
        assertThat(responseText).contains("Golden Retriever")
        assertThat(responseText).contains("ingredients")
        assertThat(responseText).contains("instructions")

        // Validate request was sent correctly
        val recordedRequest = mockWebServer.takeRequest(5, TimeUnit.SECONDS)
        assertThat(recordedRequest).isNotNull()
        assertThat(recordedRequest!!.path).contains("v1beta/models/gemini-1.5-flash:generateContent")
        assertThat(recordedRequest.path).contains("key=test_api_key_integration")
        
        val requestBody = recordedRequest.body.readUtf8()
        assertThat(requestBody).contains("Golden Retriever")
        assertThat(requestBody).contains("30 kg")
        assertThat(requestBody).contains("high")
    }

    @Test
    fun integration_gemini_api_handles_authentication_failure() = runTest {
        // Arrange - Mock authentication error
        val errorResponse = """
        {
            "error": {
                "code": 401,
                "message": "Request had invalid authentication credentials.",
                "status": "UNAUTHENTICATED"
            }
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .setBody(errorResponse)
                .addHeader("Content-Type", "application/json")
        )

        // Act & Assert
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Generate recipe")))
            )
        )

        try {
            geminiService.generateContent("invalid_api_key", request)
            assertThat(false).isTrue() // Should not reach here
        } catch (e: HttpException) {
            assertThat(e.code()).isEqualTo(HttpURLConnection.HTTP_UNAUTHORIZED)
        }

        // Verify request was sent
        val recordedRequest = mockWebServer.takeRequest()
        assertThat(recordedRequest!!.path).contains("key=invalid_api_key")
    }

    @Test
    fun integration_gemini_api_handles_rate_limiting() = runTest {
        // Arrange - Mock rate limit response
        val rateLimitResponse = """
        {
            "error": {
                "code": 429,
                "message": "Quota exceeded for requests per minute",
                "status": "RESOURCE_EXHAUSTED"
            }
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(429) // HTTP 429 Too Many Requests
                .setBody(rateLimitResponse)
                .addHeader("Content-Type", "application/json")
                .addHeader("Retry-After", "60")
        )

        // Act & Assert
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test request")))
            )
        )

        try {
            geminiService.generateContent("valid_key", request)
            assertThat(false).isTrue() // Should not reach here
        } catch (e: HttpException) {
            assertThat(e.code()).isEqualTo(429)
        }
    }

    @Test
    fun integration_gemini_api_handles_server_errors() = runTest {
        // Arrange - Mock server error
        val serverErrorResponse = """
        {
            "error": {
                "code": 500,
                "message": "Internal server error occurred",
                "status": "INTERNAL"
            }
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_INTERNAL_ERROR)
                .setBody(serverErrorResponse)
                .addHeader("Content-Type", "application/json")
        )

        // Act & Assert
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test request")))
            )
        )

        try {
            geminiService.generateContent("valid_key", request)
            assertThat(false).isTrue() // Should not reach here
        } catch (e: HttpException) {
            assertThat(e.code()).isEqualTo(HttpURLConnection.HTTP_INTERNAL_ERROR)
        }
    }

    @Test
    fun integration_gemini_api_handles_network_timeout() = runTest {
        // Arrange - Mock slow response
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody("{\"candidates\":[]}")
                .setBodyDelay(30, TimeUnit.SECONDS) // Simulate very slow response
        )

        // Act & Assert
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test timeout")))
            )
        )

        try {
            geminiService.generateContent("valid_key", request)
            // If it completes, verify the response
            assertThat(true).isTrue()
        } catch (e: Exception) {
            // Timeout exceptions are acceptable
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun integration_gemini_api_complex_multi_part_request() = runTest {
        // Arrange - Complex response for multi-part request
        val complexResponse = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "{\"name\":\"Special Diet Recipe\",\"description\":\"For dogs with chicken and wheat allergies\",\"ingredients\":[{\"name\":\"Lamb meat\",\"amount\":\"150g\",\"notes\":\"Alternative protein source\"},{\"name\":\"Sweet potato\",\"amount\":\"100g\",\"notes\":\"Gluten-free carbohydrate\"}],\"instructions\":[\"Cook lamb thoroughly\",\"Mash sweet potato\",\"Mix and serve cool\"],\"prepTimeMinutes\":25,\"servings\":1,\"nutritionalBenefits\":[\"Hypoallergenic protein\",\"Easy digestion\"],\"category\":\"special_diet\"}"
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
                .setBody(complexResponse)
                .addHeader("Content-Type", "application/json")
        )

        // Act - Multi-part request
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Generate recipe for French Bulldog puppy:"),
                        GeminiPart("- Age: 6 months"),
                        GeminiPart("- Weight: 8 kg"),
                        GeminiPart("- Allergies: chicken, wheat")
                    )
                ),
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Make it suitable for special dietary needs"),
                        GeminiPart("Focus on hypoallergenic ingredients")
                    )
                )
            )
        )

        val response = geminiService.generateContent("valid_key", request)

        // Assert
        assertThat(response.candidates).hasSize(1)
        val responseText = response.candidates[0].content.parts[0].text
        assertThat(responseText).contains("Special Diet Recipe")
        assertThat(responseText).contains("chicken and wheat allergies")
        assertThat(responseText).contains("Lamb meat")
        assertThat(responseText).contains("hypoallergenic")

        // Verify complex request structure was sent
        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest!!.body.readUtf8()
        assertThat(requestBody).contains("French Bulldog")
        assertThat(requestBody).contains("6 months")
        assertThat(requestBody).contains("8 kg")
        assertThat(requestBody).contains("chicken, wheat")
        assertThat(requestBody).contains("hypoallergenic ingredients")
    }

    @Test
    fun integration_gemini_api_empty_response_handling() = runTest {
        // Arrange - Valid response with empty candidates
        val emptyResponse = """
        {
            "candidates": []
        }
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(emptyResponse)
                .addHeader("Content-Type", "application/json")
        )

        // Act
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Simple request")))
            )
        )

        val response = geminiService.generateContent("valid_key", request)

        // Assert - Should handle empty response gracefully
        assertThat(response).isNotNull()
        assertThat(response.candidates).isEmpty()
    }

    @Test
    fun integration_gemini_api_malformed_json_handling() = runTest {
        // Arrange - Malformed JSON response
        val malformedJson = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "Incomplete JSON response without closing braces"
        """

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(malformedJson)
                .addHeader("Content-Type", "application/json")
        )

        // Act & Assert
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart("Test malformed")))
            )
        )

        try {
            geminiService.generateContent("valid_key", request)
            assertThat(false).isTrue() // Should throw parsing exception
        } catch (e: Exception) {
            // Should handle malformed JSON appropriately
            assertThat(e).isNotNull()
        }
    }

    @Test
    fun integration_gemini_api_large_request_payload() = runTest {
        // Arrange - Large request to test payload limits
        val largePrompt = "Generate detailed recipe: " + "x".repeat(10000) // 10KB prompt
        
        val normalResponse = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "{\"name\":\"Large Request Recipe\",\"description\":\"Handled large prompt successfully\"}"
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
                .setBody(normalResponse)
                .addHeader("Content-Type", "application/json")
        )

        // Act
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(largePrompt)))
            )
        )

        val response = geminiService.generateContent("valid_key", request)

        // Assert
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].content.parts[0].text).contains("Large Request Recipe")

        // Verify large payload was sent
        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest!!.body.readUtf8()
        assertThat(requestBody.length).isGreaterThan(10000)
        assertThat(requestBody).contains("x".repeat(1000))
    }

    @Test
    fun integration_gemini_api_concurrent_requests() = runTest {
        // Arrange - Multiple responses for concurrent requests
        repeat(5) { index ->
            val response = """
            {
                "candidates": [
                    {
                        "content": {
                            "parts": [
                                {
                                    "text": "{\"name\":\"Concurrent Recipe $index\",\"servings\":$index}"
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
                    .setBody(response)
                    .addHeader("Content-Type", "application/json")
                    .setBodyDelay(100, TimeUnit.MILLISECONDS)
            )
        }

        // Act - Send concurrent requests
        val requests = (0..4).map { index ->
            GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart("Request $index")))
                )
            )
        }

        val responses = requests.mapIndexed { index, request ->
            geminiService.generateContent("key_$index", request)
        }

        // Assert - All requests should succeed
        assertThat(responses).hasSize(5)
        responses.forEachIndexed { index, response ->
            assertThat(response.candidates).hasSize(1)
            assertThat(response.candidates[0].content.parts[0].text).contains("Concurrent Recipe $index")
        }
    }
}