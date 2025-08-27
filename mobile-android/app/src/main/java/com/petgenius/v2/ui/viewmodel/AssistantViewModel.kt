package com.petgenius.v2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.petgenius.v2.data.repository.AssistantRepository
import com.petgenius.v2.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para el asistente virtual
 * Maneja el estado de mensajes y conversación
 */
@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val assistantRepository: AssistantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    init {
        // Mensaje de bienvenida inicial
        val welcomeMessage = assistantRepository.createChatMessage(
            content = "¡Hola! Soy tu asistente virtual de PetGenius. Puedo ayudarte con consejos sobre alimentación, entrenamiento, salud y comportamiento de tu mascota. ¿En qué puedo ayudarte hoy?",
            isFromUser = false
        )
        _uiState.value = _uiState.value.copy(
            messages = listOf(welcomeMessage)
        )
    }

    /**
     * Envía un mensaje al asistente
     */
    fun sendMessage(content: String) {
        if (content.trim().isEmpty()) return
        
        viewModelScope.launch {
            // Agregar mensaje del usuario
            val userMessage = assistantRepository.createChatMessage(content, true)
            val currentMessages = _uiState.value.messages
            
            _uiState.value = _uiState.value.copy(
                messages = currentMessages + userMessage,
                isLoading = true,
                errorMessage = null
            )
            
            try {
                // Obtener respuesta del asistente
                val response = assistantRepository.sendMessage(content)
                val assistantMessage = assistantRepository.createChatMessage(response, false)
                
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages + assistantMessage,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error enviando mensaje"
                )
            }
        }
    }

    /**
     * Limpia la conversación
     */
    fun clearConversation() {
        val welcomeMessage = assistantRepository.createChatMessage(
            content = "¡Hola! ¿En qué puedo ayudarte hoy?",
            isFromUser = false
        )
        _uiState.value = AssistantUiState(messages = listOf(welcomeMessage))
    }

    /**
     * Limpia mensaje de error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

/**
 * Estado de la UI para el asistente
 */
data class AssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)