import functions from '@react-native-firebase/functions';

// Inicializar Firebase Functions
const firebaseFunctions = functions();

/**
 * Generar rutina personalizada usando Gemini AI via Cloud Functions
 */
export const generatePersonalizedRoutine = async (petProfile, userPreferences, difficultyLevel = 'medio') => {
  try {
    console.log('🤖 Generando rutina personalizada con Gemini AI...');
    
    const generateRoutine = firebaseFunctions.httpsCallable('generatePersonalizedRoutine');
    
    const result = await generateRoutine({
      petProfile,
      userPreferences,
      difficultyLevel
    });

    if (result.data.success) {
      console.log('✅ Rutina generada exitosamente:', result.data.routineId);
      return {
        success: true,
        routine: result.data.routine,
        routineId: result.data.routineId,
        metadata: result.data.metadata
      };
    } else {
      throw new Error('Error generando rutina');
    }

  } catch (error) {
    console.error("Error generando rutina personalizada:", error);
    return {
      success: false,
      error: "No he podido generar una rutina personalizada en este momento. Por favor, inténtalo de nuevo.",
      fallback: createFallbackRoutine(petProfile, userPreferences)
    };
  }
};

/**
 * Obtener recomendaciones inteligentes usando Gemini AI
 */
export const getSmartRecommendations = async () => {
  try {
    console.log('💡 Obteniendo recomendaciones inteligentes...');
    
    const getRecommendations = firebaseFunctions.httpsCallable('getSmartRecommendations');
    
    const result = await getRecommendations();

    if (result.data.success) {
      console.log('✅ Recomendaciones obtenidas:', result.data.recommendations.length);
      return {
        success: true,
        recommendations: result.data.recommendations,
        analysisData: result.data.analysisData,
        generatedAt: result.data.generatedAt
      };
    } else {
      return {
        success: false,
        recommendations: [],
        message: result.data.message || 'No hay recomendaciones disponibles'
      };
    }

  } catch (error) {
    console.error("Error obteniendo recomendaciones:", error);
    return {
      success: false,
      recommendations: [],
      error: "No he podido obtener recomendaciones en este momento."
    };
  }
};

/**
 * Evaluar progreso de entrenamiento usando Gemini AI
 */
export const evaluateProgress = async (routineId, sessionData, userFeedback) => {
  try {
    console.log('📊 Evaluando progreso con Gemini AI...');
    
    const evaluateProgressFunction = firebaseFunctions.httpsCallable('evaluateProgress');
    
    const result = await evaluateProgressFunction({
      routineId,
      sessionData,
      userFeedback
    });

    if (result.data.success) {
      console.log('✅ Progreso evaluado exitosamente');
      return {
        success: true,
        evaluation: result.data.evaluation,
        evaluatedAt: result.data.evaluatedAt
      };
    } else {
      throw new Error('Error evaluando progreso');
    }

  } catch (error) {
    console.error("Error evaluando progreso:", error);
    return {
      success: false,
      error: "No he podido evaluar el progreso en este momento.",
      fallback: createFallbackEvaluation()
    };
  }
};

/**
 * Rutina de respaldo cuando falla la generación con IA
 */
function createFallbackRoutine(petProfile, userPreferences) {
  return {
    title: "Entrenamiento Básico de Obediencia",
    description: "Una rutina fundamental para todas las mascotas",
    category: "basic_obedience",
    difficulty: userPreferences.difficultyLevel || "facil",
    duration_minutes: userPreferences.duration || 15,
    steps: [
      {
        title: "Comando 'Siéntate'",
        description: "Enseña a tu mascota a sentarse con refuerzo positivo",
        duration_seconds: 300,
        tips: ["Usa recompensas alimentarias", "Mantén paciencia y constancia"]
      },
      {
        title: "Comando 'Quieto'",
        description: "Practica mantener la posición durante 10-15 segundos",
        duration_seconds: 240,
        tips: ["Comienza con períodos cortos", "Refuerza cuando mantenga la posición"]
      },
      {
        title: "Comando 'Ven aquí'",
        description: "Refuerza la respuesta de llamada usando correa larga",
        duration_seconds: 360,
        tips: ["Practica en ambiente seguro", "Nunca regañes al venir"]
      }
    ],
    equipment_needed: ["Correa", "Premios", "Espacio abierto"],
    safety_notes: ["Mantén sesiones cortas", "Observa señales de estrés"],
    rewards_system: {
      points: 10,
      badges: ["primera_rutina"],
      achievements: ["Entrenador principiante"]
    }
  };
}

/**
 * Evaluación de respaldo cuando falla la evaluación con IA
 */
function createFallbackEvaluation() {
  return {
    overall_score: 7,
    strengths: ["Completó la sesión", "Mostró dedicación"],
    areas_to_improve: ["Mantener consistencia", "Practicar más frecuentemente"],
    next_session_suggestions: ["Repetir comandos básicos", "Aumentar tiempo gradualmente"],
    difficulty_adjustment: "mantener",
    motivational_message: "¡Buen trabajo! La práctica constante es la clave del éxito."
  };
}
