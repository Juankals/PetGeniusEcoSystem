package com.petgenius.v2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.petgenius.v2.R
import com.petgenius.v2.ui.viewmodel.AuthViewModel
import com.petgenius.v2.domain.model.User

/**
 * Pantalla principal con navegación a todas las funciones
 * Diseño limpio estilo dashboard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToTraining: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToBreedId: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState(
        initial = User(username = "", isAuthenticated = false, termsAccepted = false)
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header con información del usuario
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "¡Hola, ${currentUser.username}! 👋",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Bienvenido a PetGenius",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
                
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Cerrar sesión",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Grid de funciones principales
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "¿Qué quieres hacer hoy?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            // Botón Entrenamiento
            item {
                MainScreenCard(
                    title = stringResource(R.string.navigation_training),
                    description = "Ejercicios y técnicas para entrenar a tu mascota",
                    emoji = "🏋️‍♂️",
                    onClick = onNavigateToTraining
                )
            }
            
            // Botón Nutrición
            item {
                MainScreenCard(
                    title = stringResource(R.string.navigation_nutrition),
                    description = "Recetas saludables y consejos nutricionales",
                    emoji = "🍲",
                    onClick = onNavigateToNutrition
                )
            }
            
            // Botón Identificar Raza
            item {
                MainScreenCard(
                    title = stringResource(R.string.navigation_breed_id),
                    description = "Identifica la raza de tu mascota con una foto",
                    emoji = "🧬",
                    onClick = onNavigateToBreedId
                )
            }
            
            // Botón Asistente
            item {
                MainScreenCard(
                    title = stringResource(R.string.navigation_assistant),
                    description = "Consulta con nuestro asistente virtual",
                    emoji = "🤖",
                    onClick = onNavigateToAssistant
                )
            }
            
            // Espacio final
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Componente reutilizable para las tarjetas del menú principal
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreenCard(
    title: String,
    description: String,
    emoji: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji
            Text(
                text = emoji,
                fontSize = 32.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            
            // Contenido
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}