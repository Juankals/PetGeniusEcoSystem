package com.petgenius.v2.domain.model

/**
 * Modelo para mensajes del chat con el asistente
 */
data class ChatMessage(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)