package com.petgenius.v2.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.petgenius.v2.data.repository.BreedRepository
import com.petgenius.v2.domain.model.BreedIdentificationResult
import com.petgenius.v2.domain.model.MixedBreedInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de identificación de razas
 * Maneja el estado de identificación y resultados
 */
@HiltViewModel
class BreedIdViewModel @Inject constructor(
    private val breedRepository: BreedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BreedIdUiState())
    val uiState: StateFlow<BreedIdUiState> = _uiState.asStateFlow()

    /**
     * Identifica la raza a partir de una imagen
     */
    fun identifyBreed(imageBitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                identificationResult = null,
                mixedBreedInfo = null
            )
            
            try {
                val result = breedRepository.identifyBreed(imageBitmap)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    identificationResult = result,
                    showMixedBreedInput = result.isMixed
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error identificando raza"
                )
            }
        }
    }

    /**
     * Obtiene información para razas mestizas
     */
    fun getMixedBreedInfo(breedNames: List<String>) {
        if (breedNames.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Por favor, introduce al menos una raza"
            )
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val mixedInfo = breedRepository.getMixedBreedInfo(breedNames)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mixedBreedInfo = mixedInfo,
                    showMixedBreedInput = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error obteniendo información de razas mestizas"
                )
            }
        }
    }

    /**
     * Reinicia el estado para una nueva identificación
     */
    fun resetIdentification() {
        // Clean up bitmap before resetting
        val currentBitmap = _uiState.value.selectedImage
        if (currentBitmap != null && !currentBitmap.isRecycled) {
            currentBitmap.recycle()
        }
        _uiState.value = BreedIdUiState()
    }

    /**
     * Actualiza la imagen seleccionada
     */
    fun setSelectedImage(bitmap: Bitmap?) {
        // Clean up previous bitmap to prevent memory leaks
        val currentBitmap = _uiState.value.selectedImage
        if (currentBitmap != null && currentBitmap != bitmap && !currentBitmap.isRecycled) {
            currentBitmap.recycle()
        }
        
        _uiState.value = _uiState.value.copy(
            selectedImage = bitmap,
            identificationResult = null,
            mixedBreedInfo = null,
            showMixedBreedInput = false,
            errorMessage = null
        )
    }

    /**
     * Limpia mensaje de error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    /**
     * Establece un mensaje de error
     */
    fun setErrorMessage(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }
    
    /**
     * Clean up resources when ViewModel is destroyed
     */
    override fun onCleared() {
        super.onCleared()
        val currentBitmap = _uiState.value.selectedImage
        if (currentBitmap != null && !currentBitmap.isRecycled) {
            currentBitmap.recycle()
        }
    }
}

/**
 * Estado de la UI para identificación de razas
 */
data class BreedIdUiState(
    val isLoading: Boolean = false,
    val selectedImage: Bitmap? = null,
    val identificationResult: BreedIdentificationResult? = null,
    val mixedBreedInfo: MixedBreedInfo? = null,
    val showMixedBreedInput: Boolean = false,
    val errorMessage: String? = null
)