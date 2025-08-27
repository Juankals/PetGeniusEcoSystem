package com.petgenius.v2.domain.model

/**
 * Training module data model - EXACTO DEL MARKDOWN SPECIFICATIONS
 */
data class TrainingModule(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: String = "",
    val durationMinutes: Int = 0,
    val steps: List<String> = emptyList(),
    val category: String = "",
    val ageSuitable: List<String> = emptyList()
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        title = "",
        description = "",
        difficulty = "",
        durationMinutes = 0,
        steps = emptyList(),
        category = "",
        ageSuitable = emptyList()
    )
}