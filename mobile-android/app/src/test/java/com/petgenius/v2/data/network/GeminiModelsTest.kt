package com.petgenius.v2.data.network

import com.google.gson.Gson
import com.google.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

/**
 * Unit Tests for Gemini API Data Models
 * 
 * These tests validate the Gemini API data classes for:
 * - JSON serialization and deserialization
 * - Data class properties and immutability
 * - Object creation and validation
 * - Edge cases and null handling
 * - API contract compliance
 * 
 * Critical for detecting pre-compilation issues:
 * - JSON parsing errors that could cause runtime crashes
 * - Missing or incorrect field mappings
 * - Data class constructor issues
 * - Serialization configuration problems
 */
@RunWith(MockitoJUnitRunner::class)
class GeminiModelsTest {

    private val gson = Gson()

    // ============================================================================
    // GeminiRequest Tests
    // ============================================================================

    @Test
    fun `GeminiRequest creates correctly with valid contents`() {
        // Arrange
        val parts = listOf(GeminiPart("Test prompt"))
        val contents = listOf(GeminiContent(parts))
        
        // Act
        val request = GeminiRequest(contents)
        
        // Assert
        assertThat(request.contents).hasSize(1)
        assertThat(request.contents[0].parts).hasSize(1)
        assertThat(request.contents[0].parts[0].text).isEqualTo("Test prompt")
    }

    @Test
    fun `GeminiRequest handles empty contents list`() {
        // Arrange & Act
        val request = GeminiRequest(emptyList())
        
        // Assert
        assertThat(request.contents).isEmpty()
    }

    @Test
    fun `GeminiRequest handles multiple contents with multiple parts`() {
        // Arrange
        val content1 = GeminiContent(
            parts = listOf(
                GeminiPart("First part of content 1"),
                GeminiPart("Second part of content 1")
            )
        )
        val content2 = GeminiContent(
            parts = listOf(
                GeminiPart("Single part of content 2")
            )
        )
        val contents = listOf(content1, content2)
        
        // Act
        val request = GeminiRequest(contents)
        
        // Assert
        assertThat(request.contents).hasSize(2)
        assertThat(request.contents[0].parts).hasSize(2)
        assertThat(request.contents[1].parts).hasSize(1)
        assertThat(request.contents[0].parts[0].text).isEqualTo("First part of content 1")
        assertThat(request.contents[0].parts[1].text).isEqualTo("Second part of content 1")
        assertThat(request.contents[1].parts[0].text).isEqualTo("Single part of content 2")
    }

    @Test
    fun `GeminiRequest serializes to correct JSON format`() {
        // Arrange
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart("Generate a recipe for dogs"))
                )
            )
        )
        
        // Act
        val json = gson.toJson(request)
        
        // Assert
        assertThat(json).contains("\"contents\"")
        assertThat(json).contains("\"parts\"")
        assertThat(json).contains("\"text\"")
        assertThat(json).contains("Generate a recipe for dogs")
        
        // Validate it's proper JSON structure
        val parsedBack = gson.fromJson(json, GeminiRequest::class.java)
        assertThat(parsedBack.contents).hasSize(1)
        assertThat(parsedBack.contents[0].parts[0].text).isEqualTo("Generate a recipe for dogs")
    }

    // ============================================================================
    // GeminiContent Tests
    // ============================================================================

    @Test
    fun `GeminiContent creates correctly with parts list`() {
        // Arrange
        val parts = listOf(
            GeminiPart("Part 1"),
            GeminiPart("Part 2"),
            GeminiPart("Part 3")
        )
        
        // Act
        val content = GeminiContent(parts)
        
        // Assert
        assertThat(content.parts).hasSize(3)
        assertThat(content.parts[0].text).isEqualTo("Part 1")
        assertThat(content.parts[1].text).isEqualTo("Part 2")
        assertThat(content.parts[2].text).isEqualTo("Part 3")
    }

    @Test
    fun `GeminiContent handles empty parts list`() {
        // Arrange & Act
        val content = GeminiContent(emptyList())
        
        // Assert
        assertThat(content.parts).isEmpty()
    }

    @Test
    fun `GeminiContent serializes and deserializes correctly`() {
        // Arrange
        val originalContent = GeminiContent(
            parts = listOf(
                GeminiPart("Test text content"),
                GeminiPart("Another part")
            )
        )
        
        // Act
        val json = gson.toJson(originalContent)
        val deserializedContent = gson.fromJson(json, GeminiContent::class.java)
        
        // Assert
        assertThat(deserializedContent.parts).hasSize(2)
        assertThat(deserializedContent.parts[0].text).isEqualTo("Test text content")
        assertThat(deserializedContent.parts[1].text).isEqualTo("Another part")
    }

    // ============================================================================
    // GeminiPart Tests
    // ============================================================================

    @Test
    fun `GeminiPart creates correctly with text content`() {
        // Arrange & Act
        val part = GeminiPart("Sample text content")
        
        // Assert
        assertThat(part.text).isEqualTo("Sample text content")
    }

    @Test
    fun `GeminiPart handles empty text`() {
        // Arrange & Act
        val part = GeminiPart("")
        
        // Assert
        assertThat(part.text).isEmpty()
    }

    @Test
    fun `GeminiPart handles special characters and unicode`() {
        // Arrange
        val specialText = "Special chars: émojis 🐕, accénts, newlines\n\ntabs\t, quotes\"', and symbols @#$%^&*()"
        
        // Act
        val part = GeminiPart(specialText)
        
        // Assert
        assertThat(part.text).isEqualTo(specialText)
        assertThat(part.text).contains("🐕")
        assertThat(part.text).contains("émojis")
        assertThat(part.text).contains("\n")
        assertThat(part.text).contains("\t")
    }

    @Test
    fun `GeminiPart serializes and deserializes special characters correctly`() {
        // Arrange
        val originalText = "Test with émojis 🐶🦴, newlines\nand special chars: @#$%"
        val originalPart = GeminiPart(originalText)
        
        // Act
        val json = gson.toJson(originalPart)
        val deserializedPart = gson.fromJson(json, GeminiPart::class.java)
        
        // Assert
        assertThat(deserializedPart.text).isEqualTo(originalText)
        assertThat(json).contains("🐶")
        assertThat(json).contains("🦴")
    }

    // ============================================================================
    // GeminiResponse Tests
    // ============================================================================

    @Test
    fun `GeminiResponse creates correctly with candidates`() {
        // Arrange
        val candidate = GeminiCandidate(
            content = GeminiContent(parts = listOf(GeminiPart("Response text"))),
            finishReason = "STOP",
            index = 0
        )
        
        // Act
        val response = GeminiResponse(listOf(candidate))
        
        // Assert
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].index).isEqualTo(0)
        assertThat(response.candidates[0].finishReason).isEqualTo("STOP")
        assertThat(response.candidates[0].content.parts[0].text).isEqualTo("Response text")
    }

    @Test
    fun `GeminiResponse handles empty candidates list`() {
        // Arrange & Act
        val response = GeminiResponse(emptyList())
        
        // Assert
        assertThat(response.candidates).isEmpty()
    }

    @Test
    fun `GeminiResponse deserializes from realistic API JSON`() {
        // Arrange - Realistic Gemini API response
        val apiResponseJson = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "{\"name\": \"Chicken Rice Recipe\", \"ingredients\": [\"chicken\", \"rice\"]}"
                            }
                        ]
                    },
                    "finishReason": "STOP",
                    "index": 0
                }
            ]
        }
        """
        
        // Act
        val response = gson.fromJson(apiResponseJson, GeminiResponse::class.java)
        
        // Assert
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].index).isEqualTo(0)
        assertThat(response.candidates[0].finishReason).isEqualTo("STOP")
        assertThat(response.candidates[0].content.parts).hasSize(1)
        val responseText = response.candidates[0].content.parts[0].text
        assertThat(responseText).contains("Chicken Rice Recipe")
        assertThat(responseText).contains("chicken")
        assertThat(responseText).contains("rice")
    }

    // ============================================================================
    // GeminiCandidate Tests
    // ============================================================================

    @Test
    fun `GeminiCandidate creates correctly with all fields`() {
        // Arrange
        val content = GeminiContent(parts = listOf(GeminiPart("Candidate response")))
        
        // Act
        val candidate = GeminiCandidate(
            content = content,
            finishReason = "STOP",
            index = 0
        )
        
        // Assert
        assertThat(candidate.content.parts[0].text).isEqualTo("Candidate response")
        assertThat(candidate.finishReason).isEqualTo("STOP")
        assertThat(candidate.index).isEqualTo(0)
    }

    @Test
    fun `GeminiCandidate handles null finishReason`() {
        // Arrange
        val content = GeminiContent(parts = listOf(GeminiPart("Test")))
        
        // Act
        val candidate = GeminiCandidate(
            content = content,
            finishReason = null,
            index = 1
        )
        
        // Assert
        assertThat(candidate.finishReason).isNull()
        assertThat(candidate.index).isEqualTo(1)
        assertThat(candidate.content.parts[0].text).isEqualTo("Test")
    }

    @Test
    fun `GeminiCandidate handles various finishReason values`() {
        // Arrange & Act
        val stopCandidate = GeminiCandidate(
            content = GeminiContent(parts = listOf(GeminiPart("Complete"))),
            finishReason = "STOP",
            index = 0
        )
        
        val maxTokensCandidate = GeminiCandidate(
            content = GeminiContent(parts = listOf(GeminiPart("Truncated"))),
            finishReason = "MAX_TOKENS",
            index = 1
        )
        
        val safetyCandidate = GeminiCandidate(
            content = GeminiContent(parts = listOf(GeminiPart("Blocked"))),
            finishReason = "SAFETY",
            index = 2
        )
        
        // Assert
        assertThat(stopCandidate.finishReason).isEqualTo("STOP")
        assertThat(maxTokensCandidate.finishReason).isEqualTo("MAX_TOKENS")
        assertThat(safetyCandidate.finishReason).isEqualTo("SAFETY")
    }

    // ============================================================================
    // Integration and Edge Case Tests
    // ============================================================================

    @Test
    fun `complete request-response cycle serialization works correctly`() {
        // Arrange - Create full request
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart("Generate a dog recipe with chicken and rice"),
                        GeminiPart("Make it suitable for adult Golden Retrievers")
                    )
                )
            )
        )
        
        // Simulate server response
        val responseJson = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": [
                            {
                                "text": "Mock recipe JSON response here"
                            }
                        ]
                    },
                    "finishReason": "STOP",
                    "index": 0
                }
            ]
        }
        """
        
        // Act - Serialize request and deserialize response
        val requestJson = gson.toJson(request)
        val response = gson.fromJson(responseJson, GeminiResponse::class.java)
        
        // Assert - Validate complete cycle
        assertThat(requestJson).contains("Generate a dog recipe")
        assertThat(requestJson).contains("Golden Retrievers")
        assertThat(response.candidates[0].content.parts[0].text).contains("Mock recipe JSON")
    }

    @Test
    fun `models handle malformed JSON gracefully during deserialization`() {
        // Arrange - JSON with missing required fields
        val incompleteJson = """
        {
            "candidates": [
                {
                    "content": {
                        "parts": []
                    }
                }
            ]
        }
        """
        
        // Act
        val response = gson.fromJson(incompleteJson, GeminiResponse::class.java)
        
        // Assert - Should handle missing fields gracefully
        assertThat(response.candidates).hasSize(1)
        assertThat(response.candidates[0].content.parts).isEmpty()
        assertThat(response.candidates[0].finishReason).isNull()
        assertThat(response.candidates[0].index).isEqualTo(0) // Default int value
    }

    @Test
    fun `models preserve data immutability and structure`() {
        // Arrange
        val originalPart = GeminiPart("Original text")
        val originalContent = GeminiContent(listOf(originalPart))
        val originalRequest = GeminiRequest(listOf(originalContent))
        
        // Act - Create copies and verify independence
        val copiedPart = originalPart.copy(text = "Modified text")
        val copiedContent = originalContent.copy(parts = listOf(copiedPart))
        val copiedRequest = originalRequest.copy(contents = listOf(copiedContent))
        
        // Assert - Original should remain unchanged
        assertThat(originalPart.text).isEqualTo("Original text")
        assertThat(originalContent.parts[0].text).isEqualTo("Original text")
        assertThat(originalRequest.contents[0].parts[0].text).isEqualTo("Original text")
        
        // Copies should have new values
        assertThat(copiedPart.text).isEqualTo("Modified text")
        assertThat(copiedContent.parts[0].text).isEqualTo("Modified text")
        assertThat(copiedRequest.contents[0].parts[0].text).isEqualTo("Modified text")
    }

    @Test
    fun `models handle extremely large text content`() {
        // Arrange - Create very large text content
        val largeText = "x".repeat(100000) // 100KB of text
        
        // Act
        val part = GeminiPart(largeText)
        val content = GeminiContent(listOf(part))
        val request = GeminiRequest(listOf(content))
        
        // Assert
        assertThat(part.text).hasLength(100000)
        assertThat(content.parts[0].text).hasLength(100000)
        assertThat(request.contents[0].parts[0].text).hasLength(100000)
        
        // Test serialization doesn't break
        val json = gson.toJson(request)
        assertThat(json).contains("x".repeat(1000)) // Should contain the pattern
    }
}