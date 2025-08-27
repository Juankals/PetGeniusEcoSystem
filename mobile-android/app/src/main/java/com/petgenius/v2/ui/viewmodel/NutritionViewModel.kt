package com.petgenius.v2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.petgenius.v2.data.repository.NutritionRepository
import com.petgenius.v2.domain.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de nutrición
 * Maneja el estado de recetas y filtros
 */
@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val nutritionRepository: NutritionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NutritionUiState())
    val uiState: StateFlow<NutritionUiState> = _uiState.asStateFlow()

    init {
        loadRecipes()
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val recipes = nutritionRepository.getRecipes()
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    allRecipes = recipes,
                    filteredRecipes = recipes
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error cargando recetas"
                )
            }
        }
    }

    /**
     * Filtra recetas por tipo de mascota
     */
    fun filterByPetType(petType: String) {
        viewModelScope.launch {
            val filtered = if (petType == "Todos") {
                _uiState.value.allRecipes
            } else {
                nutritionRepository.getRecipesByPetType(petType)
            }
            
            _uiState.value = _uiState.value.copy(
                filteredRecipes = filtered,
                selectedPetType = petType
            )
        }
    }

    /**
     * Obtiene una receta específica por ID
     */
    fun getRecipe(id: String): Recipe? {
        return nutritionRepository.getRecipe(id)
    }

    /**
     * Limpia mensaje de error
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

/**
 * Estado de la UI para nutrición
 */
data class NutritionUiState(
    val isLoading: Boolean = false,
    val allRecipes: List<Recipe> = emptyList(),
    val filteredRecipes: List<Recipe> = emptyList(),
    val selectedPetType: String = "Todos",
    val errorMessage: String? = null
)