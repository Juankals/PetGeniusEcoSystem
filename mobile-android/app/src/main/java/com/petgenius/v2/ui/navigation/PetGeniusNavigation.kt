package com.petgenius.v2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
// import androidx.hilt.navigation.compose.hiltViewModel  // TEMPORARILY DISABLED
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.petgenius.v2.ui.screens.AssistantScreen
import com.petgenius.v2.ui.screens.BreedIdentificationScreen
import com.petgenius.v2.ui.screens.LoginScreen
import com.petgenius.v2.ui.screens.MainScreen
import com.petgenius.v2.ui.screens.NutritionScreen
import com.petgenius.v2.ui.screens.TermsAcceptanceScreen
import com.petgenius.v2.ui.screens.TrainingScreen
import com.petgenius.v2.ui.viewmodel.AuthViewModel
import com.petgenius.v2.domain.model.User

/**
 * Definición de rutas de navegación
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object TermsAcceptance : Screen("terms_acceptance")
    object Main : Screen("main")
    object Training : Screen("training")
    object Nutrition : Screen("nutrition")
    object BreedId : Screen("breed_id")
    object Assistant : Screen("assistant")
}

/**
 * Navegación principal de la aplicación
 * Maneja el flujo de autenticación y navegación entre pantallas
 */
@Composable
fun PetGeniusNavigation(
    navController: NavHostController = rememberNavController()
    // authViewModel: AuthViewModel = hiltViewModel()  // TEMPORARILY DISABLED FOR TESTING
) {
    /* TEMPORARILY DISABLED FOR TESTING - HILT NOT AVAILABLE
    val currentUser by authViewModel.currentUser.collectAsState(
        initial = User(username = "", authToken = "", isAuthenticated = false, termsAccepted = false)
    )
    
    // Handle navigation based on authentication state changes with improved race condition handling
    LaunchedEffect(currentUser.isAuthenticated, currentUser.termsAccepted, currentUser.username) {
        // Solo navegar si tenemos un estado válido (no es el estado inicial vacío)
        if (currentUser.username.isNotEmpty() || currentUser.isAuthenticated || currentUser.termsAccepted) {
            val currentRoute = navController.currentDestination?.route
            
            when {
                !currentUser.isAuthenticated -> {
                    if (currentRoute != Screen.Login.route) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                currentUser.isAuthenticated && !currentUser.termsAccepted -> {
                    if (currentRoute != Screen.TermsAcceptance.route) {
                        navController.navigate(Screen.TermsAcceptance.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
                currentUser.isAuthenticated && currentUser.termsAccepted -> {
                    // Solo navegar a Main si estamos en Login o TermsAcceptance
                    if (currentRoute == Screen.Login.route || currentRoute == Screen.TermsAcceptance.route) {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }
        }
    }
    */
    
    // Use a safe default start destination - Login is always safe
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    // Navigation handled by LaunchedEffect based on auth state
                }
            )
        }
        
        composable(Screen.TermsAcceptance.route) {
            TermsAcceptanceScreen(
                onTermsAccepted = {
                    // Navigation handled by LaunchedEffect based on auth state
                    // Terms acceptance is now handled internally by the screen
                }
            )
        }
        
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToTraining = { 
                    navController.navigate(Screen.Training.route) 
                },
                onNavigateToNutrition = { 
                    navController.navigate(Screen.Nutrition.route) 
                },
                onNavigateToBreedId = { 
                    navController.navigate(Screen.BreedId.route) 
                },
                onNavigateToAssistant = { 
                    navController.navigate(Screen.Assistant.route) 
                },
                onLogout = {
                    // authViewModel.logout()  // TEMPORARILY DISABLED
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Training.route) {
            TrainingScreen(
                onBackPressed = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Nutrition.route) {
            NutritionScreen(
                onBackPressed = { navController.popBackStack() }
            )
        }
        
        composable(Screen.BreedId.route) {
            BreedIdentificationScreen(
                onBackPressed = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Assistant.route) {
            AssistantScreen(
                onBackPressed = { navController.popBackStack() }
            )
        }
    }
}