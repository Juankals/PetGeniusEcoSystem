package com.petgenius.v2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.petgenius.v2.R
import com.petgenius.v2.domain.model.Badge
import com.petgenius.v2.domain.model.TrainingModule
import com.petgenius.v2.ui.components.ProgressBar
import com.petgenius.v2.ui.viewmodel.TrainingViewModel

/**
 * Pantalla de entrenamiento con módulos y progreso
 * Basada en la funcionalidad del proyecto original
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(
    onBackPressed: () -> Unit,
    viewModel: TrainingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // TopBar
        TopAppBar(
            title = { 
                Text(
                    text = stringResource(R.string.training_title),
                    fontWeight = FontWeight.Bold
                ) 
            },
            navigationIcon = {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sección de progreso
                item {
                    uiState.trainingProgress?.let { progress ->
                        ProgressSection(progress)
                    }
                }

                // Sección de medallas
                item {
                    uiState.trainingProgress?.let { progress ->
                        BadgesSection(progress.badges)
                    }
                }

                // Sección de módulos de entrenamiento
                item {
                    Text(
                        text = "Módulos de Entrenamiento",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(uiState.trainingModules) { module ->
                    TrainingModuleCard(
                        module = module,
                        onModuleClick = { /* Implementar navegación a detalle */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressSection(progress: com.petgenius.v2.domain.model.TrainingProgress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Tu Progreso",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${progress.completedExercises}/${progress.totalExercises} ejercicios completados",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            ProgressBar(
                current = progress.completedExercises,
                total = progress.totalExercises
            )
        }
    }
}

@Composable
private fun BadgesSection(badges: List<Badge>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Medallas Obtenidas",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                badges.forEach { badge ->
                    BadgeItem(badge = badge)
                }
            }
        }
    }
}

@Composable
private fun BadgeItem(badge: Badge) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = badge.iconEmoji,
            fontSize = 32.sp,
            color = if (badge.isUnlocked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            }
        )
        
        Text(
            text = badge.title,
            fontSize = 10.sp,
            color = if (badge.isUnlocked) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrainingModuleCard(
    module: TrainingModule,
    onModuleClick: (String) -> Unit
) {
    Card(
        onClick = { onModuleClick(module.id) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono del módulo
            Text(
                text = module.iconEmoji,
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            
            // Contenido del módulo
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = module.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = module.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { },
                        label = { 
                            Text(
                                text = module.difficulty,
                                fontSize = 10.sp
                            ) 
                        }
                    )
                    
                    AssistChip(
                        onClick = { },
                        label = { 
                            Text(
                                text = module.duration,
                                fontSize = 10.sp
                            ) 
                        }
                    )
                }
            }
            
            // Indicador de completado
            if (module.isCompleted) {
                Text(
                    text = "✅",
                    fontSize = 20.sp
                )
            }
        }
    }
}