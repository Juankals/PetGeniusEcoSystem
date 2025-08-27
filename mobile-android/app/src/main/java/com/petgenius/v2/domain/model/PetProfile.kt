package com.petgenius.v2.domain.model

/**
 * Pet profile data model - EXACTO DEL MARKDOWN SPECIFICATIONS
 */
data class PetProfile(
    val id: String = "",
    val name: String = "",
    val breed: String = "",
    val ageMonths: Int = 0,
    val weight: Double = 0.0,
    val allergies: List<String> = emptyList(),
    val healthConditions: List<String> = emptyList(),
    val activityLevel: String = "medium", // low, medium, high
    val photoUrl: String = "",
    val ownerId: String = ""
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        name = "",
        breed = "",
        ageMonths = 0,
        weight = 0.0,
        allergies = emptyList(),
        healthConditions = emptyList(),
        activityLevel = "medium",
        photoUrl = "",
        ownerId = ""
    )
}