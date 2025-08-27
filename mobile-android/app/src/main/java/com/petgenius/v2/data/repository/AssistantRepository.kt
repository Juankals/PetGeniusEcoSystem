package com.petgenius.v2.data.repository

import com.petgenius.v2.domain.model.ChatMessage
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Repositorio para el asistente virtual
 * Simula respuestas inteligentes sin necesidad de API externa
 */
@Singleton
class AssistantRepository @Inject constructor() {

    // Respuestas predefinidas basadas en palabras clave
    private val responses = mapOf(
        "alimentar" to listOf(
            "Para alimentar a tu mascota correctamente, es importante establecer horarios regulares. Los perros adultos necesitan 2 comidas al día, mientras que los cachorros necesitan 3-4 comidas.",
            "La cantidad de comida depende del peso y edad de tu mascota. Consulta las indicaciones del fabricante y ajusta según la actividad física de tu mascota.",
            "Evita darle chocolate, cebolla, ajo, uvas y alimentos muy condimentados a tu mascota, ya que pueden ser tóxicos."
        ),
        "entrenar" to listOf(
            "El entrenamiento debe ser consistente y usar refuerzo positivo. Recompensa inmediatamente después del comportamiento deseado.",
            "Sesiones cortas de 5-10 minutos son más efectivas que sesiones largas. Los perros se cansan mentalmente rápido.",
            "La paciencia es clave. Cada mascota aprende a su propio ritmo. Mantén las sesiones divertidas y positivas."
        ),
        "salud" to listOf(
            "Es importante llevar a tu mascota al veterinario regularmente para chequeos preventivos y vacunas.",
            "Observa cambios en el apetito, comportamiento o energía de tu mascota, pueden ser signos de problemas de salud.",
            "El ejercicio regular y una dieta balanceada son fundamentales para mantener a tu mascota saludable."
        ),
        "comportamiento" to listOf(
            "Los cambios súbitos de comportamiento pueden indicar estrés, aburrimiento o problemas de salud.",
            "La socialización temprana es crucial para desarrollar un comportamiento equilibrado en cachorros.",
            "El juego es una forma natural de ejercicio y estimulación mental para tu mascota."
        )
    )

    private val defaultResponses = listOf(
        "¡Hola! Soy tu asistente virtual de PetGenius. Puedo ayudarte con consejos sobre alimentación, entrenamiento, salud y comportamiento de tu mascota.",
        "Esa es una pregunta interesante. En general, cada mascota es única y lo mejor es observar sus necesidades individuales.",
        "Te recomiendo consultar con un veterinario para obtener consejos específicos para tu mascota.",
        "¿Hay algo específico sobre el cuidado de tu mascota en lo que pueda ayudarte?",
        "Recuerda que el amor, la paciencia y la consistencia son la clave para una relación exitosa con tu mascota."
    )

    suspend fun sendMessage(message: String): String {
        // Simula tiempo de procesamiento
        delay(1000 + Random.nextLong(1000))

        val lowercaseMessage = message.lowercase()
        
        // Busca palabras clave en el mensaje
        for ((keyword, keywordResponses) in responses) {
            if (lowercaseMessage.contains(keyword)) {
                return keywordResponses.random()
            }
        }

        // Si no encuentra palabras clave, devuelve una respuesta por defecto
        return defaultResponses.random()
    }

    fun createChatMessage(content: String, isFromUser: Boolean): ChatMessage {
        return ChatMessage(
            id = System.currentTimeMillis().toString(),
            content = content,
            isFromUser = isFromUser
        )
    }
}