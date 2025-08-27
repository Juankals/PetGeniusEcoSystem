package com.petgenius.v2.domain.model

/**
 * Data class representing a single ingredient in a pet recipe.
 * 
 * This class contains all the information needed for a recipe ingredient,
 * including name, amount, and optional notes explaining the ingredient's
 * purpose or specific considerations for the pet.
 * 
 * @property name Name of the ingredient (e.g., "Chicken breast", "Sweet potato")
 * @property amount Exact quantity/amount (e.g., "200g", "1 cup", "2 tablespoons")
 * @property notes Optional notes explaining why this ingredient is beneficial or any special considerations
 */
data class RecipeIngredient(
    val name: String = "",
    val amount: String = "",
    val notes: String = ""
) {
    // No-argument constructor required for Firestore
    constructor() : this(
        name = "",
        amount = "",
        notes = ""
    )
}