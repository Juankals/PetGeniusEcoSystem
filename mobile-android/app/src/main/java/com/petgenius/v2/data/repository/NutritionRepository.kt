package com.petgenius.v2.data.repository

import com.petgenius.v2.domain.model.Recipe
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio para datos de nutrición y recetas
 * Basado en los datos del proyecto original
 */
@Singleton
class NutritionRepository @Inject constructor() {

    // Datos de recetas basados en el proyecto original
    private val recipes = listOf(
        Recipe(
            id = "1",
            title = "Pollo con Verduras",
            petType = "Perro",
            prepTime = "30 min",
            iconEmoji = "🍗",
            ingredients = listOf(
                "2 tazas de pollo deshuesado",
                "1 taza de brócoli",
                "1/2 taza de zanahoria",
                "1 taza de arroz integral",
                "1 cucharada de aceite de oliva"
            ),
            instructions = listOf(
                "Cocinar el pollo hasta que esté bien hecho",
                "Hervir las verduras hasta que estén tiernas",
                "Cocinar el arroz según las instrucciones del paquete",
                "Mezclar todos los ingredientes y dejar enfriar",
                "Servir en porciones apropiadas para tu mascota"
            ),
            description = "Una comida balanceada rica en proteínas y vitaminas"
        ),
        Recipe(
            id = "2",
            title = "Salmón con Batata",
            petType = "Gato",
            prepTime = "25 min",
            iconEmoji = "🐟",
            ingredients = listOf(
                "200g de salmón fresco",
                "1 batata mediana",
                "1/4 taza de guisantes",
                "1 cucharada de aceite de pescado"
            ),
            instructions = listOf(
                "Hornear el salmón a 180°C por 15 minutos",
                "Cocinar la batata hasta que esté suave",
                "Hervir los guisantes por 5 minutos",
                "Desmenuzar el salmón y mezclar con los demás ingredientes",
                "Servir a temperatura ambiente"
            ),
            description = "Rico en ácidos grasos omega-3 para un pelaje brillante"
        ),
        Recipe(
            id = "3",
            title = "Treats de Calabaza",
            petType = "Ambos",
            prepTime = "45 min",
            iconEmoji = "🎃",
            ingredients = listOf(
                "1 taza de puré de calabaza",
                "2 huevos",
                "1/2 taza de avena",
                "1/4 taza de harina integral"
            ),
            instructions = listOf(
                "Precalentar el horno a 175°C",
                "Mezclar todos los ingredientes en un bowl",
                "Formar pequeñas galletas en una bandeja",
                "Hornear por 25-30 minutos hasta que estén doradas",
                "Dejar enfriar completamente antes de servir"
            ),
            description = "Snacks saludables ricos en fibra y beta-caroteno"
        ),
        Recipe(
            id = "4",
            title = "Caldo Nutritivo",
            petType = "Perro",
            prepTime = "2 horas",
            iconEmoji = "🍲",
            ingredients = listOf(
                "1 hueso de ternera con médula",
                "2 litros de agua",
                "1 zanahoria",
                "1 apio",
                "Perejil fresco"
            ),
            instructions = listOf(
                "Colocar el hueso en agua fría y llevar a ebullición",
                "Reducir el fuego y cocinar a fuego lento por 2 horas",
                "Agregar las verduras en la última hora de cocción",
                "Colar el caldo y dejar enfriar",
                "Servir como complemento o sobre el alimento seco"
            ),
            description = "Caldo rico en minerales para fortalecer huesos y articulaciones"
        )
    )

    fun getRecipes(): List<Recipe> {
        return recipes
    }

    fun getRecipe(id: String): Recipe? {
        return recipes.find { it.id == id }
    }

    fun getRecipesByPetType(petType: String): List<Recipe> {
        return recipes.filter { it.petType == petType || it.petType == "Ambos" }
    }
}