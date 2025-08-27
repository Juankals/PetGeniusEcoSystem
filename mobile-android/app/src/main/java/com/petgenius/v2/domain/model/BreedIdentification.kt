package com.petgenius.v2.domain.model

/**
 * Modelo para el resultado de identificación de razas
 */
data class BreedIdentificationResult(
    val identifiedBreeds: List<BreedInfo>,
    val confidence: Float = 0f,
    val isMixed: Boolean = false,
    val message: String = ""
)

// BreedInfo is defined in BreedInfo.kt - using that class

/**
 * Modelo para información de razas mestizas
 */
data class MixedBreedInfo(
    val breedNames: List<String>,
    val combinedInfo: String,
    val positiveMessage: String
)