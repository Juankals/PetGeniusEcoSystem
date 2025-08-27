package com.petgenius.v2.domain.model

/**
 * Breed information data model - EXACTO DEL MARKDOWN SPECIFICATIONS
 */
data class BreedInfo(
    val id: String = "",
    val name: String = "",
    val sizeCategory: String = "",
    val temperament: List<String> = emptyList(),
    val exerciseNeeds: String = "",
    val groomingNeeds: String = "",
    val goodWithKids: Boolean = false,
    val commonAllergies: List<String> = emptyList(),
    val healthIssues: List<String> = emptyList(),
    val description: String = ""
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        name = "",
        sizeCategory = "",
        temperament = emptyList(),
        exerciseNeeds = "",
        groomingNeeds = "",
        goodWithKids = false,
        commonAllergies = emptyList(),
        healthIssues = emptyList(),
        description = ""
    )
}