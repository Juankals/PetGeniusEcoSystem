package com.petgenius.v2.domain.model

/**
 * Modelo para recetas de comida para mascotas
 */
data class Recipe(
    val id: String,
    val title: String,
    val petType: String, // "Perro", "Gato", "Ambos"
    val prepTime: String, // "15 min", "30 min", etc.
    val iconEmoji: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val description: String = ""
)