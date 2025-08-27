package com.petgenius.v2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.petgenius.v2.data.repository.TrainingRepository
import com.petgenius.v2.domain.model.TrainingModule
import com.petgenius.v2.domain.model.TrainingProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de entrenamiento
 * Maneja el estado de módulos y progreso de entrenamiento
 */
@HiltViewModel
class TrainingViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainingUiState())
    val uiState: StateFlow<TrainingUiState> = _uiState.asStateFlow()

    init {
        loadTrainingData()
    }

    private fun loadTrainingData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val modules = trainingRepository.getTrainingModules()
                val progress = trainingRepository.getTrainingProgress()
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    trainingModules = modules,
                    trainingProgress = progress
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error cargando datos de entrenamiento"
                )
            }
        }
    }

    /**
     * Obtiene un módulo específico por ID
     */
    fun getTrainingModule(id: String): TrainingModule? {
        return trainingRepository.getTrainingModule(id)
    }

    /**
     * Simula completar un módulo de entrenamiento
     */
    fun completeTrainingModule(moduleId: String) {
        // En una implementación real, esto actualizaría la base de datos
        // Por ahora, solo lo simulamos
        viewModelScope.launch {
            // Aquí se implementaría la lógica de completar módulo
        }
    }

    /**
     * Limpia mensaje de error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

/**
 * Estado de la UI para entrenamiento
 */
data class TrainingUiState(
    val isLoading: Boolean = false,
    val trainingModules: List<TrainingModule> = emptyList(),
    val trainingProgress: TrainingProgress? = null,
    val errorMessage: String? = null
)