const functions = require('firebase-functions');
const admin = require('firebase-admin');
const { GoogleGenerativeAI } = require('@google/generative-ai');

// Inicializar Firebase Admin SDK
admin.initializeApp();

// Inicializar Gemini AI con API key directa (para testing)
const GEMINI_API_KEY = "AIzaSyAsHm3TcMtEJJ8jWok9P3xfcDxGZDwNvec";
const genAI = new GoogleGenerativeAI(GEMINI_API_KEY);
const model = genAI.getGenerativeModel({ model: 'gemini-1.5-flash' });

// Configuración
const GEMINI_CONFIG = {
  temperature: 0.7,
  topK: 40,
  topP: 0.95,
  maxOutputTokens: 2048,
};

/**
 * Cloud Function: Generar rutina personalizada con Gemini AI
 * 
 * Entrada:
 * - petProfile: { breed, age, energyLevel, experience, specialNeeds }
 * - userPreferences: { duration, space, equipment, goals }
 * - difficultyLevel: 'facil' | 'medio' | 'dificil'
 * 
 * Salida:
 * - routineId: ID de la rutina generada
 * - routine: Objeto de rutina completo
 */
exports.generatePersonalizedRoutine = functions.https.onCall(async (data, context) => {
  try {
    // 1. Validar autenticación
    if (!context.auth) {
      throw new functions.https.HttpsError(
        'unauthenticated',
        'Usuario debe estar autenticado'
      );
    }

    const userId = context.auth.uid;
    console.log(`🤖 Generando rutina personalizada para usuario: ${userId}`);

    // 2. Validar datos de entrada
    const { petProfile, userPreferences, difficultyLevel = 'medio' } = data;
    
    if (!petProfile || !userPreferences) {
      throw new functions.https.HttpsError(
        'invalid-argument',
        'Faltan datos del perfil de mascota o preferencias de usuario'
      );
    }

    // 3. Crear prompt optimizado para Gemini
    const prompt = createPersonalizedRoutinePrompt(petProfile, userPreferences, difficultyLevel);
    
    console.log('📝 Prompt generado para Gemini AI');

    // 4. Llamar a Gemini AI
    const result = await model.generateContent({
      contents: [{ role: 'user', parts: [{ text: prompt }] }],
      generationConfig: GEMINI_CONFIG
    });

    const response = await result.response;
    const routineText = response.text();
    
    console.log('🧠 Respuesta recibida de Gemini AI');

    // 5. Parsear y validar respuesta
    let routineData;
    try {
      // Limpiar respuesta (a veces Gemini incluye ```json)
      const cleanText = routineText
        .replace(/```json\n?/g, '')
        .replace(/```\n?/g, '')
        .trim();
      
      routineData = JSON.parse(cleanText);
    } catch (parseError) {
      console.error('❌ Error parseando respuesta de Gemini:', parseError);
      console.error('Raw response:', routineText);
      
      throw new functions.https.HttpsError(
        'internal',
        'Error procesando respuesta de IA'
      );
    }

    // 6. Validar estructura de rutina
    if (!validateRoutineStructure(routineData)) {
      throw new functions.https.HttpsError(
        'internal',
        'Rutina generada no tiene estructura válida'
      );
    }

    // 7. Enriquecer rutina con metadatos
    const enrichedRoutine = {
      ...routineData,
      created_by: 'ai',
      user_id: userId,
      ai_personalized: true,
      ai_model: 'gemini-pro',
      ai_prompt_version: '1.0',
      pet_profile: petProfile,
      user_preferences: userPreferences,
      generation_timestamp: admin.firestore.FieldValue.serverTimestamp(),
      created_at: admin.firestore.FieldValue.serverTimestamp(),
      updated_at: admin.firestore.FieldValue.serverTimestamp()
    };

    // 8. Guardar en Firestore
    const routineRef = await admin.firestore()
      .collection('training_routines')
      .add(enrichedRoutine);

    console.log(`✅ Rutina personalizada creada: ${routineRef.id}`);

    // 9. Actualizar estadísticas del usuario
    await updateUserAIStats(userId, 'routine_generated');

    // 10. Retornar resultado
    return {
      success: true,
      routineId: routineRef.id,
      routine: routineData,
      metadata: {
        aiGenerated: true,
        model: 'gemini-pro',
        timestamp: new Date().toISOString()
      }
    };

  } catch (error) {
    console.error('❌ Error en generatePersonalizedRoutine:', error);
    
    if (error instanceof functions.https.HttpsError) {
      throw error;
    }
    
    throw new functions.https.HttpsError(
      'internal',
      `Error generando rutina personalizada: ${error.message}`
    );
  }
});

/**
 * Cloud Function: Obtener recomendaciones inteligentes
 */
exports.getSmartRecommendations = functions.https.onCall(async (data, context) => {
  try {
    // 1. Validar autenticación
    if (!context.auth) {
      throw new functions.https.HttpsError(
        'unauthenticated',
        'Usuario debe estar autenticado'
      );
    }

    const userId = context.auth.uid;
    console.log(`💡 Generando recomendaciones para usuario: ${userId}`);

    // 2. Obtener historial del usuario
    const userProgressDoc = await admin.firestore()
      .collection('user_training_progress')
      .doc(userId)
      .get();

    if (!userProgressDoc.exists) {
      return { 
        recommendations: [],
        message: 'No hay historial suficiente para recomendaciones'
      };
    }

    const userProgress = userProgressDoc.data();
    const { routines_completed = [], favorite_categories = [], pet_preferences = {} } = userProgress;

    // 3. Analizar patrones de entrenamiento
    const analysisData = analyzeTrainingPatterns(routines_completed, favorite_categories);
    
    // 4. Crear prompt para recomendaciones
    const prompt = createRecommendationsPrompt(analysisData, pet_preferences, userProgress);
    
    // 5. Llamar a Gemini AI
    const result = await model.generateContent({
      contents: [{ role: 'user', parts: [{ text: prompt }] }],
      generationConfig: {
        ...GEMINI_CONFIG,
        maxOutputTokens: 1024 // Menos tokens para recomendaciones
      }
    });

    const response = await result.response;
    const recommendationsText = response.text();

    // 6. Parsear recomendaciones
    let recommendations;
    try {
      const cleanText = recommendationsText
        .replace(/```json\n?/g, '')
        .replace(/```\n?/g, '')
        .trim();
      
      recommendations = JSON.parse(cleanText);
    } catch (parseError) {
      console.error('❌ Error parseando recomendaciones:', parseError);
      throw new functions.https.HttpsError(
        'internal',
        'Error procesando recomendaciones de IA'
      );
    }

    // 7. Actualizar recomendaciones del usuario en Firestore
    await admin.firestore()
      .collection('user_training_progress')
      .doc(userId)
      .update({
        ai_recommendations: recommendations.recommendations || [],
        last_recommendation_update: admin.firestore.FieldValue.serverTimestamp()
      });

    // 8. Actualizar estadísticas
    await updateUserAIStats(userId, 'recommendations_generated');

    console.log(`✅ ${recommendations.recommendations?.length || 0} recomendaciones generadas`);

    return {
      success: true,
      recommendations: recommendations.recommendations || [],
      analysisData,
      generatedAt: new Date().toISOString()
    };

  } catch (error) {
    console.error('❌ Error en getSmartRecommendations:', error);
    
    if (error instanceof functions.https.HttpsError) {
      throw error;
    }
    
    throw new functions.https.HttpsError(
      'internal',
      `Error generando recomendaciones: ${error.message}`
    );
  }
});

/**
 * Cloud Function: Evaluar progreso y dar feedback con IA
 */
exports.evaluateProgress = functions.https.onCall(async (data, context) => {
  try {
    if (!context.auth) {
      throw new functions.https.HttpsError('unauthenticated', 'Authentication required');
    }

    const userId = context.auth.uid;
    const { routineId, sessionData, userFeedback } = data;

    console.log(`📊 Evaluando progreso para rutina: ${routineId}`);

    // 1. Obtener datos de la rutina
    const routineDoc = await admin.firestore()
      .collection('training_routines')
      .doc(routineId)
      .get();

    if (!routineDoc.exists) {
      throw new functions.https.HttpsError('not-found', 'Rutina no encontrada');
    }

    const routine = routineDoc.data();

    // 2. Crear prompt de evaluación
    const evaluationPrompt = createProgressEvaluationPrompt(routine, sessionData, userFeedback);

    // 3. Obtener evaluación de Gemini
    const result = await model.generateContent({
      contents: [{ role: 'user', parts: [{ text: evaluationPrompt }] }],
      generationConfig: GEMINI_CONFIG
    });

    const response = await result.response;
    const evaluationText = response.text();

    // 4. Parsear evaluación
    let evaluation;
    try {
      const cleanText = evaluationText
        .replace(/```json\n?/g, '')
        .replace(/```\n?/g, '')
        .trim();
      
      evaluation = JSON.parse(cleanText);
    } catch (parseError) {
      console.error('❌ Error parseando evaluación:', parseError);
      throw new functions.https.HttpsError('internal', 'Error procesando evaluación');
    }

    // 5. Guardar evaluación
    await admin.firestore()
      .collection('ai_evaluations')
      .add({
        user_id: userId,
        routine_id: routineId,
        session_data: sessionData,
        user_feedback: userFeedback,
        ai_evaluation: evaluation,
        created_at: admin.firestore.FieldValue.serverTimestamp()
      });

    return {
      success: true,
      evaluation,
      evaluatedAt: new Date().toISOString()
    };

  } catch (error) {
    console.error('❌ Error evaluando progreso:', error);
    throw new functions.https.HttpsError('internal', error.message);
  }
});

/**
 * UTILIDADES - Crear prompt para rutina personalizada
 */
function createPersonalizedRoutinePrompt(petProfile, userPreferences, difficultyLevel) {
  return `
Eres un experto en entrenamiento canino con 20 años de experiencia. Crea una rutina de entrenamiento personalizada y segura.

PERFIL DE LA MASCOTA:
- Raza: ${petProfile.breed || 'Mixta'}
- Edad: ${petProfile.age || 'Adulto'}
- Nivel de energía: ${petProfile.energyLevel || 'Medio'}
- Experiencia previa: ${petProfile.experience || 'Principiante'}
- Necesidades especiales: ${petProfile.specialNeeds?.join(', ') || 'Ninguna'}

PREFERENCIAS DEL USUARIO:
- Duración deseada: ${userPreferences.duration || 20} minutos
- Espacio disponible: ${userPreferences.space || 'Interior'}
- Equipamiento: ${userPreferences.equipment?.join(', ') || 'Básico'}
- Objetivos: ${userPreferences.goals?.join(', ') || 'Entrenamiento general'}

NIVEL DE DIFICULTAD: ${difficultyLevel}

INSTRUCCIONES ESPECÍFICAS:
1. La rutina DEBE ser apropiada para la raza, edad y experiencia
2. Usar solo el equipamiento disponible mencionado
3. Incluir medidas de seguridad específicas
4. Todos los pasos deben tener duración realista
5. Incluir tips específicos para la raza/edad

FORMATO DE RESPUESTA (JSON ESTRICTO - sin texto adicional):
{
  "title": "Título descriptivo y específico",
  "description": "Descripción breve enfocada en los objetivos",
  "category": "basic_obedience|scent_work|physical_exercise|behavior|mental_stimulation",
  "difficulty": "${difficultyLevel}",
  "duration_minutes": ${userPreferences.duration || 20},
  "age_suitable": ["cachorro|adulto|senior"],
  "breed_compatible": ["pequeno|mediano|grande"],
  "steps": [
    {
      "title": "Nombre específico del ejercicio",
      "description": "Instrucciones detalladas paso a paso",
      "duration_seconds": 120,
      "tips": [
        "Tip específico para esta raza/edad",
        "Consejo de seguridad relevante",
        "Modificación si es necesaria"
      ]
    }
  ],
  "equipment_needed": ["elemento1", "elemento2"],
  "safety_notes": [
    "Nota de seguridad específica para la raza",
    "Precaución relevante para la edad",
    "Señales de estrés a observar"
  ],
  "rewards_system": {
    "points": 15,
    "badges": ["badge_id_relevant"],
    "achievements": ["achievement_description"]
  }
}

IMPORTANTE: Responde ÚNICAMENTE con el JSON válido, sin explicaciones adicionales.
`;
}

/**
 * UTILIDADES - Crear prompt para recomendaciones
 */
function createRecommendationsPrompt(analysisData, petPreferences, userProgress) {
  return `
Analiza el historial de entrenamiento y recomienda 3 rutinas específicas que sean progresivas y mantengan el interés.

ANÁLISIS DEL USUARIO:
- Rutinas completadas: ${analysisData.totalCompleted}
- Categoría favorita: ${analysisData.favoriteCategory || 'No definida'}
- Nivel promedio: ${analysisData.averageDifficulty || 'Principiante'}
- Duración promedio preferida: ${analysisData.averageDuration || 20} minutos
- Última actividad: ${analysisData.lastActivity || 'Hace tiempo'}
- Racha actual: ${userProgress.current_streak || 0} días

PERFIL MASCOTA:
${JSON.stringify(petPreferences, null, 2)}

PATRONES DETECTADOS:
- Consistencia: ${analysisData.consistency || 'Variable'}
- Progresión: ${analysisData.progression || 'En desarrollo'}
- Áreas de mejora: ${analysisData.improvementAreas?.join(', ') || 'Por determinar'}

GENERA 3 RECOMENDACIONES que:
1. Progresen naturalmente desde su nivel actual
2. Mantengan su interés basado en patrones
3. Aborden áreas de oportunidad detectadas

FORMATO JSON:
{
  "recommendations": [
    {
      "reason": "Razón específica basada en su historial",
      "category": "categoría_sugerida",
      "difficulty_suggested": "nivel_apropiado",
      "duration_minutes": número,
      "priority": 1,
      "benefit": "Beneficio específico para su progreso",
      "next_steps": "Qué hacer después de esta rutina"
    }
  ]
}

Responde solo con el JSON válido.
`;
}

/**
 * UTILIDADES - Crear prompt de evaluación de progreso
 */
function createProgressEvaluationPrompt(routine, sessionData, userFeedback) {
  return `
Evalúa el progreso del usuario en esta sesión de entrenamiento y proporciona feedback constructivo.

RUTINA REALIZADA:
- Título: ${routine.title}
- Dificultad: ${routine.difficulty}
- Duración planificada: ${routine.duration_minutes} min

DATOS DE LA SESIÓN:
- Duración real: ${sessionData.actualDuration || 0} min
- Pasos completados: ${sessionData.stepsCompleted || 0}/${routine.steps?.length || 0}
- Interrupciones: ${sessionData.interruptions || 0}

FEEDBACK DEL USUARIO:
- Dificultad percibida (1-5): ${userFeedback.difficulty || 3}
- Disfrute (1-5): ${userFeedback.enjoyment || 3}
- Respuesta de la mascota: ${userFeedback.petResponse || 'Normal'}
- Comentarios: ${userFeedback.comments || 'Sin comentarios'}

PROPORCIONA EVALUACIÓN EN JSON:
{
  "overall_score": número_1_a_10,
  "strengths": ["Fortaleza identificada", "Otra fortaleza"],
  "areas_to_improve": ["Área de mejora", "Otra área"],
  "next_session_suggestions": ["Sugerencia específica", "Otra sugerencia"],
  "difficulty_adjustment": "mantener|aumentar|reducir",
  "motivational_message": "Mensaje positivo y específico"
}
`;
}

/**
 * UTILIDADES - Validar estructura de rutina generada
 */
function validateRoutineStructure(routine) {
  const required = ['title', 'description', 'category', 'difficulty', 'duration_minutes', 'steps'];
  
  for (const field of required) {
    if (!routine[field]) {
      console.error(`❌ Campo requerido faltante: ${field}`);
      return false;
    }
  }
  
  if (!Array.isArray(routine.steps) || routine.steps.length === 0) {
    console.error('❌ Steps debe ser array no vacío');
    return false;
  }
  
  // Validar cada paso
  for (const step of routine.steps) {
    if (!step.title || !step.description || !step.duration_seconds) {
      console.error('❌ Paso con estructura inválida:', step);
      return false;
    }
  }
  
  return true;
}

/**
 * UTILIDADES - Analizar patrones de entrenamiento
 */
function analyzeTrainingPatterns(completedRoutines, favoriteCategories) {
  const total = completedRoutines.length;
  
  if (total === 0) {
    return {
      totalCompleted: 0,
      favoriteCategory: null,
      averageDifficulty: 'facil',
      averageDuration: 15,
      consistency: 'nueva',
      progression: 'inicial'
    };
  }
  
  // Análisis básico
  const difficulties = completedRoutines.map(r => r.difficulty_rating || 3);
  const avgDifficulty = difficulties.reduce((a, b) => a + b, 0) / difficulties.length;
  
  const durations = completedRoutines.map(r => r.duration_actual || 15);
  const avgDuration = durations.reduce((a, b) => a + b, 0) / durations.length;
  
  return {
    totalCompleted: total,
    favoriteCategory: favoriteCategories[0] || 'basic_obedience',
    averageDifficulty: avgDifficulty > 4 ? 'dificil' : avgDifficulty > 2 ? 'medio' : 'facil',
    averageDuration: Math.round(avgDuration),
    consistency: total > 10 ? 'alta' : total > 5 ? 'media' : 'baja',
    progression: avgDifficulty > 3 ? 'avanzado' : 'en_desarrollo',
    improvementAreas: total < 5 ? ['consistency'] : ['progression', 'variety']
  };
}

/**
 * UTILIDADES - Actualizar estadísticas de IA del usuario
 */
async function updateUserAIStats(userId, action) {
  try {
    const statsRef = admin.firestore()
      .collection('user_ai_stats')
      .doc(userId);
    
    await statsRef.set({
      [`${action}_count`]: admin.firestore.FieldValue.increment(1),
      [`last_${action}`]: admin.firestore.FieldValue.serverTimestamp(),
      last_activity: admin.firestore.FieldValue.serverTimestamp()
    }, { merge: true });
    
  } catch (error) {
    console.error('❌ Error actualizando stats de IA:', error);
    // No fallar la función principal por esto
  }
}

// Exportar configuración para testing
exports.testHelpers = {
  createPersonalizedRoutinePrompt,
  createRecommendationsPrompt,
  validateRoutineStructure,
  analyzeTrainingPatterns
};