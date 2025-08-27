package com.petgenius.v2.data.repository

import android.graphics.Bitmap
import com.petgenius.v2.domain.model.BreedIdentificationResult
import com.petgenius.v2.domain.model.BreedInfo
import com.petgenius.v2.domain.model.MixedBreedInfo
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Repositorio para identificación de razas
 * Simula la funcionalidad del proyecto original sin necesidad de backend
 */
@Singleton
class BreedRepository @Inject constructor() {

    // Datos estáticos de razas para simulación
    private val breedDatabase = mapOf(
        "Labrador Retriever" to BreedInfo(
            name = "Labrador Retriever",
            description = "Perro amigable, enérgico y leal. Excelente para familias.",
            temperament = "Amigable, Activo, Extrovertido",
            size = "Mediano a Grande (25-36 kg)",
            lifespan = "10-12 años",
            healthIssues = "Displasia de cadera, problemas oculares",
            groomingNeeds = "Moderado - cepillado regular",
            exerciseNeeds = "Alto - necesita mucho ejercicio diario"
        ),
        "Pastor Alemán" to BreedInfo(
            name = "Pastor Alemán",
            description = "Perro inteligente, versátil y leal. Excelente perro de trabajo.",
            temperament = "Inteligente, Leal, Versátil",
            size = "Grande (22-40 kg)",
            lifespan = "9-13 años",
            healthIssues = "Displasia de cadera y codo, problemas digestivos",
            groomingNeeds = "Alto - requiere cepillado frecuente",
            exerciseNeeds = "Alto - necesita estimulación física y mental"
        ),
        "Golden Retriever" to BreedInfo(
            name = "Golden Retriever",
            description = "Perro gentil, inteligente y amigable. Perfecto para familias con niños.",
            temperament = "Gentil, Inteligente, Amigable",
            size = "Mediano a Grande (25-34 kg)",
            lifespan = "10-12 años",
            healthIssues = "Problemas cardíacos, cáncer, displasia de cadera",
            groomingNeeds = "Alto - pelo largo requiere cepillado diario",
            exerciseNeeds = "Moderado a Alto - le gusta nadar y jugar"
        ),
        "Bulldog Francés" to BreedInfo(
            name = "Bulldog Francés",
            description = "Perro pequeño, cariñoso y adaptable. Ideal para apartamentos.",
            temperament = "Cariñoso, Alerta, Juguetón",
            size = "Pequeño (8-14 kg)",
            lifespan = "10-14 años",
            healthIssues = "Problemas respiratorios, problemas de columna",
            groomingNeeds = "Bajo - cepillado ocasional",
            exerciseNeeds = "Bajo a Moderado - paseos cortos"
        ),
        "Border Collie" to BreedInfo(
            name = "Border Collie",
            description = "Perro extremadamente inteligente y energético. Necesita mucha estimulación mental.",
            temperament = "Inteligente, Enérgico, Alerta",
            size = "Mediano (12-20 kg)",
            lifespan = "12-15 años",
            healthIssues = "Displasia de cadera, epilepsia, problemas oculares",
            groomingNeeds = "Moderado a Alto - pelo doble requiere cepillado regular",
            exerciseNeeds = "Muy Alto - necesita actividad mental y física intensa"
        )
    )

    /**
     * Simula la identificación de raza a partir de una imagen
     */
    suspend fun identifyBreed(imageBitmap: Bitmap): BreedIdentificationResult {
        // Simula tiempo de procesamiento
        delay(2000 + Random.nextLong(1000))
        
        // Simula diferentes resultados
        val simulatedBreeds = breedDatabase.values.toList()
        val selectedBreed = simulatedBreeds.random()
        val confidence = 0.65f + Random.nextFloat() * 0.3f // 65% - 95%
        
        // Simula si es mestizo (30% de probabilidad)
        val isMixed = Random.nextFloat() < 0.3f
        
        return if (isMixed) {
            BreedIdentificationResult(
                identifiedBreeds = listOf(selectedBreed),
                confidence = confidence,
                isMixed = true,
                message = "Tu mascota parece ser mestiza. ¿Puedes ayudarme indicando qué razas crees que están involucradas?"
            )
        } else {
            BreedIdentificationResult(
                identifiedBreeds = listOf(selectedBreed),
                confidence = confidence,
                isMixed = false,
                message = "Identificación completada con éxito"
            )
        }
    }

    /**
     * Obtiene información combinada para razas mestizas
     */
    suspend fun getMixedBreedInfo(breedNames: List<String>): MixedBreedInfo {
        delay(1000)
        
        val validBreeds = breedNames.mapNotNull { name ->
            breedDatabase[name] ?: findSimilarBreed(name)
        }
        
        if (validBreeds.isEmpty()) {
            return MixedBreedInfo(
                breedNames = breedNames,
                combinedInfo = "No se pudo encontrar información específica para las razas mencionadas, pero los perros mestizos suelen ser muy saludables y únicos.",
                positiveMessage = "¡Los perros mestizos son maravillosos! Su diversidad genética a menudo los hace más resistentes a enfermedades."
            )
        }
        
        val combinedTraits = combineBreedTraits(validBreeds)
        
        return MixedBreedInfo(
            breedNames = breedNames,
            combinedInfo = combinedTraits,
            positiveMessage = "¡Tu mascota mestiza tiene lo mejor de múltiples razas! Esto los hace únicos y especiales."
        )
    }

    private fun findSimilarBreed(searchName: String): BreedInfo? {
        val normalizedSearch = searchName.lowercase().trim()
        return breedDatabase.values.find { breed ->
            breed.name.lowercase().contains(normalizedSearch) ||
            normalizedSearch.contains(breed.name.lowercase().split(" ").first())
        }
    }

    private fun combineBreedTraits(breeds: List<BreedInfo>): String {
        val temperaments = breeds.map { it.temperament }.distinct()
        val sizes = breeds.map { it.size }.distinct()
        val exercises = breeds.map { it.exerciseNeeds }.distinct()
        
        return buildString {
            append("Características combinadas:\n\n")
            append("Temperamento: ${temperaments.joinToString(", ")}\n\n")
            append("Tamaño esperado: ${sizes.joinToString(" o ")}\n\n")
            append("Necesidades de ejercicio: ${exercises.joinToString(" y ")}\n\n")
            append("Esta combinación puede resultar en una mascota con rasgos únicos de ambas razas. ")
            append("Es importante socializar bien y proporcionar ejercicio adecuado basado en las necesidades más altas de las razas involucradas.")
        }
    }
}