package com.petgenius.v2.data.repository

import com.petgenius.v2.domain.model.Badge
import com.petgenius.v2.domain.model.TrainingModule
import com.petgenius.v2.domain.model.TrainingProgress
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio para datos de entrenamiento
 * Contiene data estática basada en el proyecto original
 */
@Singleton
class TrainingRepository @Inject constructor() {

    // Datos estáticos de entrenamiento basados en el proyecto original
    private val trainingModules = listOf(
        TrainingModule(
            id = "1",
            title = "Comando 'Siéntate'",
            description = "Enseña a tu mascota el comando básico de sentarse",
            difficulty = "Fácil",
            duration = "5 min",
            iconEmoji = "🪑"
        ),
        TrainingModule(
            id = "2",
            title = "Comando 'Ven aquí'",
            description = "Entrenamiento para que tu mascota venga cuando la llames",
            difficulty = "Medio",
            duration = "10 min",
            iconEmoji = "👋"
        ),
        TrainingModule(
            id = "3",
            title = "Comando 'Quieto'",
            description = "Enseña paciencia y autocontrol a tu mascota",
            difficulty = "Medio",
            duration = "8 min",
            iconEmoji = "✋"
        ),
        TrainingModule(
            id = "4",
            title = "Caminar con correa",
            description = "Técnicas para caminar sin tirar de la correa",
            difficulty = "Difícil",
            duration = "15 min",
            iconEmoji = "🦮"
        ),
        TrainingModule(
            id = "5",
            title = "Socialización básica",
            description = "Cómo presentar tu mascota a otros animales y personas",
            difficulty = "Medio",
            duration = "12 min",
            iconEmoji = "🤝"
        )
    )

    private val badges = listOf(
        Badge(
            id = "1",
            title = "Primer Paso",
            description = "Completó su primer ejercicio",
            iconEmoji = "🥇",
            isUnlocked = true
        ),
        Badge(
            id = "2",
            title = "Constante",
            description = "Completó 5 ejercicios",
            iconEmoji = "🔥",
            isUnlocked = false
        ),
        Badge(
            id = "3",
            title = "Maestro",
            description = "Completó todos los módulos básicos",
            iconEmoji = "👑",
            isUnlocked = false
        )
    )

    fun getTrainingModules(): List<TrainingModule> {
        return trainingModules
    }

    fun getTrainingProgress(): TrainingProgress {
        // Simula progreso basado en datos del proyecto original
        return TrainingProgress(
            completedExercises = 2,
            totalExercises = trainingModules.size,
            badges = badges
        )
    }

    fun getTrainingModule(id: String): TrainingModule? {
        return trainingModules.find { it.id == id }
    }
}