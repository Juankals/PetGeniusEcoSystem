package com.petgenius.v2.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.petgenius.v2.ui.navigation.PetGeniusNavigation
import com.petgenius.v2.ui.theme.PetGeniusV2Theme
// import dagger.hilt.android.AndroidEntryPoint  // TEMPORARILY DISABLED

/**
 * Main Activity that hosts the entire PetGenius application.
 * Simplified structure with clean separation of concerns.
 */
// @AndroidEntryPoint  // TEMPORARILY DISABLED FOR TESTING
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
    }
    
    // Extracted UI setup for better organization and testability
    private fun setupUI() {
        enableEdgeToEdge()
        setContent {
            PetGeniusV2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Extracted navigation for better maintainability
                    PetGeniusNavigation()
                }
            }
        }
    }
}