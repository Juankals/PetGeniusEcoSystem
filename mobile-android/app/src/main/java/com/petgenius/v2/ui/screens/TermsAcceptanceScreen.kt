package com.petgenius.v2.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.petgenius.v2.R
import com.petgenius.v2.ui.viewmodel.AuthViewModel

/**
 * Pantalla de aceptación de términos y condiciones
 * Muestra información legal simplificada
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAcceptanceScreen(
    onTermsAccepted: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var termsAccepted by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val uiState by authViewModel.uiState.collectAsState()
    
    // Track if operation is in progress to prevent double clicks
    var operationInProgress by remember { mutableStateOf(false) }
    
    // Handle successful terms acceptance
    LaunchedEffect(uiState.isLoginSuccessful) {
        if (uiState.isLoginSuccessful && !uiState.isLoading) {
            operationInProgress = false
            onTermsAccepted()
            authViewModel.resetLoginSuccess()
        }
    }
    
    // Reset operation flag when loading stops
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            operationInProgress = false
        }
    }
    
    // Accessibility strings for semantics
    val termsContentDescription = stringResource(R.string.terms_content_description)
    val termsToggleAction = stringResource(R.string.terms_toggle_action)
    val termsAcceptedState = stringResource(R.string.terms_accepted_state)
    val termsNotAcceptedState = stringResource(R.string.terms_not_accepted_state)
    val termsCheckboxDescription = stringResource(R.string.terms_checkbox_description)
    val termsButtonDisabled = stringResource(R.string.terms_button_disabled)
    val termsButtonProcessing = stringResource(R.string.terms_button_processing)
    val termsButtonEnabled = stringResource(R.string.terms_button_enabled)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icono
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = stringResource(R.string.shield_icon_description),
            modifier = Modifier.size(60.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Título
        Text(
            text = stringResource(R.string.terms_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Contenido de términos con indicador de scroll
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .semantics {
                    contentDescription = termsContentDescription
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Box {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(scrollState)
                ) {
                Text(
                    text = "Términos de Uso",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = """
                        PetGenius V2 es una aplicación de demostración diseñada para ayudar en el cuidado de mascotas.
                        
                        Al usar esta aplicación, aceptas que:
                        
                        • Esta es una versión de demostración con fines educativos
                        • Los consejos proporcionados son generales y no reemplazan la consulta veterinaria
                        • La identificación de razas es simulada y puede no ser precisa
                        • No se recopilan datos personales sensibles
                        • Puedes usar la app sin registrarte
                        
                        Política de Privacidad:
                        
                        • Solo guardamos preferencias básicas en tu dispositivo
                        • No compartimos información con terceros
                        • Puedes borrar todos los datos desde la configuración
                        • No se realizan conexiones a servidores externos
                        
                        Esta aplicación fue reconstruida siguiendo buenas prácticas de Android con fines demostrativos.
                    """.trimIndent(),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )
                }
                
                // Indicador de scroll - solo visible cuando hay contenido scrolleable
                if (scrollState.canScrollForward || scrollState.canScrollBackward) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (scrollState.canScrollBackward) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = stringResource(R.string.terms_scroll_up),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (scrollState.canScrollForward) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.terms_scroll_down),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Checkbox de aceptación con accesibilidad mejorada
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = termsToggleAction
                ) {
                    if (!operationInProgress) {
                        termsAccepted = !termsAccepted
                    }
                }
                .semantics(mergeDescendants = true) {
                    stateDescription = if (termsAccepted) termsAcceptedState else termsNotAcceptedState
                    role = Role.Checkbox
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { 
                    if (!operationInProgress) {
                        termsAccepted = it
                    }
                },
                modifier = Modifier.semantics {
                    contentDescription = termsCheckboxDescription
                }
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = stringResource(R.string.terms_checkbox_label),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Mostrar error si existe
        uiState.errorMessage?.let { errorMessage ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { authViewModel.clearError() }
                    ) {
                        Text(
                            text = stringResource(R.string.close_error),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        
        // Botón de continuar con estados de loading
        Button(
            onClick = {
                if (!operationInProgress && termsAccepted) {
                    operationInProgress = true
                    authViewModel.acceptTerms()
                }
            },
            enabled = termsAccepted && !operationInProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics {
                    contentDescription = when {
                        !termsAccepted -> termsButtonDisabled
                        operationInProgress -> termsButtonProcessing
                        else -> termsButtonEnabled
                    }
                },
            shape = RoundedCornerShape(12.dp)
        ) {
            if (uiState.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.terms_processing),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.accept),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}