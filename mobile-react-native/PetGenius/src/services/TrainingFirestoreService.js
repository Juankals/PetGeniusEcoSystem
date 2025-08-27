import firestore from '@react-native-firebase/firestore';
import auth from '@react-native-firebase/auth';
import { Alert } from 'react-native';

/**
 * Servicio completo para manejo de rutinas de entrenamiento en Firestore
 * Implementa fallback automático y manejo robusto de errores
 */
class TrainingFirestoreService {
  constructor() {
    this.db = firestore();
    this.auth = auth();
    this.categoriesRef = this.db.collection('training_categories');
    this.routinesRef = this.db.collection('training_routines');
    this.progressRef = this.db.collection('user_training_progress');
    this.sessionsRef = this.db.collection('training_sessions');
    
    // Cache local para mejorar performance
    this.cache = {
      categories: null,
      lastCacheUpdate: null,
      cacheExpiryMinutes: 30
    };
    
    // Estado de conectividad
    this.isOnline = true;
    this.setupConnectionListener();
  }

  /**
   * Configurar listener de conectividad
   */
  setupConnectionListener() {
    this.db.settings({
      persistence: true // Habilitar cache offline
    });
    
    // Listener para detectar cuando volvemos online
    this.db.enableNetwork().then(() => {
      this.isOnline = true;
      console.log('🌐 Firestore online');
    }).catch(() => {
      this.isOnline = false;
      console.log('📱 Firestore offline');
    });
  }

  /**
   * Obtener usuario actual
   */
  getCurrentUser() {
    return this.auth.currentUser;
  }

  /**
   * Validar autenticación
   */
  validateAuth() {
    const user = this.getCurrentUser();
    if (!user) {
      throw new Error('Usuario no autenticado');
    }
    return user;
  }

  /**
   * Verificar si el cache es válido
   */
  isCacheValid(cacheTimestamp) {
    if (!cacheTimestamp) return false;
    
    const now = new Date().getTime();
    const cacheAge = now - cacheTimestamp;
    const cacheExpiryMs = this.cache.cacheExpiryMinutes * 60 * 1000;
    
    return cacheAge < cacheExpiryMs;
  }

  /**
   * CATEGORÍAS - Obtener todas las categorías de entrenamiento
   */
  async getCategories(useCache = true) {
    try {
      // Verificar cache primero
      if (useCache && this.cache.categories && this.isCacheValid(this.cache.lastCacheUpdate)) {
        console.log('📦 Usando categorías desde cache');
        return this.cache.categories;
      }

      console.log('🔄 Obteniendo categorías desde Firestore...');
      const snapshot = await this.categoriesRef
        .orderBy('order', 'asc')
        .get({ source: this.isOnline ? 'default' : 'cache' });
      
      const categories = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data(),
        // Seleccionar idioma apropiado basado en configuración
        displayName: doc.data().name, // Usar i18n en el futuro
        displayDescription: doc.data().description
      }));

      // Actualizar cache
      this.cache.categories = categories;
      this.cache.lastCacheUpdate = new Date().getTime();

      console.log(`✅ ${categories.length} categorías obtenidas`);
      return categories;

    } catch (error) {
      console.error('❌ Error obteniendo categorías:', error);
      
      // Devolver cache como fallback si existe
      if (this.cache.categories) {
        console.log('📦 Usando categorías desde cache como fallback');
        return this.cache.categories;
      }
      
      throw new Error(`Error cargando categorías: ${error.message}`);
    }
  }

  /**
   * RUTINAS - Obtener rutinas por categoría con filtros
   */
  async getRoutinesByCategory(categoryId, filters = {}) {
    try {
      console.log(`🔍 Obteniendo rutinas para categoría: ${categoryId}`);
      
      // Referencia a la categoría
      const categoryRef = this.categoriesRef.doc(categoryId);
      let query = this.routinesRef.where('category', '==', categoryRef);

      // Aplicar filtros dinámicos
      if (filters.difficulty) {
        query = query.where('difficulty', '==', filters.difficulty);
        console.log(`🎯 Filtro dificultad: ${filters.difficulty}`);
      }
      
      if (filters.maxDuration) {
        query = query.where('duration_minutes', '<=', filters.maxDuration);
        console.log(`⏱️ Filtro duración máxima: ${filters.maxDuration} min`);
      }
      
      if (filters.ageSuitable) {
        query = query.where('age_suitable', 'array-contains', filters.ageSuitable);
        console.log(`🐕 Filtro edad: ${filters.ageSuitable}`);
      }
      
      if (filters.breedCompatible) {
        query = query.where('breed_compatible', 'array-contains', filters.breedCompatible);
        console.log(`📏 Filtro tamaño: ${filters.breedCompatible}`);
      }

      // Ejecutar consulta
      const snapshot = await query
        .orderBy('created_at', 'desc')
        .limit(filters.limit || 20)
        .get({ source: this.isOnline ? 'default' : 'cache' });

      const routines = snapshot.docs.map(doc => {
        const data = doc.data();
        return {
          id: doc.id,
          ...data,
          // Procesar pasos para incluir idioma
          steps: data.steps?.map(step => ({
            ...step,
            displayTitle: step.title,
            displayDescription: step.description,
            displayTips: step.tips || []
          })) || [],
          // Metadatos útiles
          estimatedCalories: this.estimateCaloriesBurn(data.duration_minutes, data.difficulty),
          difficultyLevel: this.getDifficultyLevel(data.difficulty),
          categoryId: categoryId
        };
      });

      console.log(`✅ ${routines.length} rutinas obtenidas para ${categoryId}`);
      return routines;

    } catch (error) {
      console.error('❌ Error obteniendo rutinas:', error);
      throw new Error(`Error cargando rutinas: ${error.message}`);
    }
  }

  /**
   * RUTINAS - Obtener rutina específica por ID
   */
  async getRoutineById(routineId) {
    try {
      console.log(`🔍 Obteniendo rutina: ${routineId}`);
      
      const doc = await this.routinesRef
        .doc(routineId)
        .get({ source: this.isOnline ? 'default' : 'cache' });

      if (!doc.exists) {
        throw new Error('Rutina no encontrada');
      }

      const routine = {
        id: doc.id,
        ...doc.data(),
        steps: doc.data().steps?.map(step => ({
          ...step,
          displayTitle: step.title,
          displayDescription: step.description,
          displayTips: step.tips || []
        })) || []
      };

      console.log(`✅ Rutina obtenida: ${routine.title}`);
      return routine;

    } catch (error) {
      console.error('❌ Error obteniendo rutina:', error);
      throw new Error(`Error cargando rutina: ${error.message}`);
    }
  }

  /**
   * PROGRESO - Obtener progreso del usuario actual
   */
  async getUserProgress() {
    try {
      const user = this.validateAuth();
      console.log(`📊 Obteniendo progreso para usuario: ${user.uid}`);

      const doc = await this.progressRef
        .doc(user.uid)
        .get({ source: this.isOnline ? 'default' : 'cache' });
      
      if (doc.exists) {
        const progress = doc.data();
        console.log(`✅ Progreso obtenido: ${progress.routines_completed?.length || 0} rutinas completadas`);
        return {
          ...progress,
          // Calcular estadísticas adicionales
          completionRate: this.calculateCompletionRate(progress),
          currentLevel: this.calculateUserLevel(progress),
          nextLevelProgress: this.calculateNextLevelProgress(progress)
        };
      }
      
      // Crear progreso inicial para nuevo usuario
      console.log('🆕 Creando progreso inicial para nuevo usuario');
      const initialProgress = {
        routines_completed: [],
        current_streak: 0,
        total_points: 0,
        badges_earned: [],
        favorite_categories: [],
        pet_preferences: {},
        ai_recommendations: [],
        created_at: firestore.FieldValue.serverTimestamp(),
        last_activity: firestore.FieldValue.serverTimestamp()
      };

      await this.progressRef.doc(user.uid).set(initialProgress);
      
      return {
        ...initialProgress,
        completionRate: 0,
        currentLevel: 1,
        nextLevelProgress: 0
      };

    } catch (error) {
      console.error('❌ Error obteniendo progreso del usuario:', error);
      throw new Error(`Error cargando progreso: ${error.message}`);
    }
  }

  /**
   * SESIONES - Iniciar nueva sesión de entrenamiento
   */
  async startTrainingSession(routineId) {
    try {
      const user = this.validateAuth();
      console.log(`🚀 Iniciando sesión para rutina: ${routineId}`);

      const sessionData = {
        user_id: user.uid,
        routine_id: routineId,
        started_at: firestore.FieldValue.serverTimestamp(),
        current_step: 0,
        status: 'active',
        step_progress: [],
        device_info: {
          platform: 'react-native',
          timestamp: new Date().toISOString()
        },
        kotlin_timer_data: {}
      };

      const sessionRef = await this.sessionsRef.add(sessionData);
      console.log(`✅ Sesión iniciada: ${sessionRef.id}`);
      
      return sessionRef.id;

    } catch (error) {
      console.error('❌ Error iniciando sesión:', error);
      throw new Error(`Error iniciando entrenamiento: ${error.message}`);
    }
  }

  /**
   * SESIONES - Actualizar progreso de sesión
   */
  async updateSessionProgress(sessionId, stepIndex, stepData = {}) {
    try {
      const user = this.validateAuth();
      console.log(`📝 Actualizando progreso sesión: ${sessionId}, paso: ${stepIndex}`);

      const updateData = {
        current_step: stepIndex,
        [`step_progress.${stepIndex}`]: {
          completed_at: firestore.FieldValue.serverTimestamp(),
          duration_actual: stepData.duration || 0,
          notes: stepData.notes || '',
          ...stepData
        },
        last_updated: firestore.FieldValue.serverTimestamp()
      };

      await this.sessionsRef.doc(sessionId).update(updateData);
      console.log(`✅ Progreso actualizado para paso ${stepIndex}`);

    } catch (error) {
      console.error('❌ Error actualizando progreso:', error);
      throw new Error(`Error actualizando progreso: ${error.message}`);
    }
  }

  /**
   * SESIONES - Completar rutina completa
   */
  async completeRoutine(sessionId, routineId, totalDuration, difficultyRating = 5, notes = '') {
    try {
      const user = this.validateAuth();
      console.log(`🎉 Completando rutina: ${routineId}`);

      const batch = this.db.batch();

      // 1. Actualizar sesión como completada
      const sessionRef = this.sessionsRef.doc(sessionId);
      batch.update(sessionRef, {
        status: 'completed',
        completed_at: firestore.FieldValue.serverTimestamp(),
        total_duration_minutes: totalDuration,
        difficulty_rating: difficultyRating,
        completion_notes: notes
      });

      // 2. Actualizar progreso del usuario
      const progressRef = this.progressRef.doc(user.uid);
      const completionRecord = {
        routine_id: routineId,
        session_id: sessionId,
        completed_at: firestore.FieldValue.serverTimestamp(),
        duration_actual: totalDuration,
        difficulty_rating: difficultyRating,
        notes: notes
      };

      batch.update(progressRef, {
        routines_completed: firestore.FieldValue.arrayUnion(completionRecord),
        total_points: firestore.FieldValue.increment(this.calculatePointsEarned(totalDuration, difficultyRating)),
        last_activity: firestore.FieldValue.serverTimestamp(),
        // Actualizar racha si corresponde
        current_streak: firestore.FieldValue.increment(1)
      });

      await batch.commit();
      console.log(`✅ Rutina completada exitosamente`);
      
      return {
        success: true,
        pointsEarned: this.calculatePointsEarned(totalDuration, difficultyRating),
        sessionId,
        routineId
      };

    } catch (error) {
      console.error('❌ Error completando rutina:', error);
      throw new Error(`Error completando rutina: ${error.message}`);
    }
  }

  /**
   * SESIONES - Pausar sesión activa
   */
  async pauseSession(sessionId) {
    try {
      console.log(`⏸️ Pausando sesión: ${sessionId}`);
      
      await this.sessionsRef.doc(sessionId).update({
        status: 'paused',
        paused_at: firestore.FieldValue.serverTimestamp()
      });

      console.log(`✅ Sesión pausada`);
      return true;

    } catch (error) {
      console.error('❌ Error pausando sesión:', error);
      throw new Error(`Error pausando sesión: ${error.message}`);
    }
  }

  /**
   * SESIONES - Reanudar sesión pausada
   */
  async resumeSession(sessionId) {
    try {
      console.log(`▶️ Reanudando sesión: ${sessionId}`);
      
      await this.sessionsRef.doc(sessionId).update({
        status: 'active',
        resumed_at: firestore.FieldValue.serverTimestamp()
      });

      console.log(`✅ Sesión reanudada`);
      return true;

    } catch (error) {
      console.error('❌ Error reanudando sesión:', error);
      throw new Error(`Error reanudando sesión: ${error.message}`);
    }
  }

  /**
   * UTILIDADES - Calcular calorías estimadas
   */
  estimateCaloriesBurn(durationMinutes, difficulty) {
    const baseCalories = durationMinutes * 3; // 3 cal/min base
    const multiplier = {
      'facil': 1,
      'medio': 1.5,
      'dificil': 2
    };
    return Math.round(baseCalories * (multiplier[difficulty] || 1));
  }

  /**
   * UTILIDADES - Obtener nivel de dificultad numérico
   */
  getDifficultyLevel(difficulty) {
    const levels = {
      'facil': 1,
      'medio': 2, 
      'dificil': 3
    };
    return levels[difficulty] || 1;
  }

  /**
   * UTILIDADES - Calcular puntos ganados
   */
  calculatePointsEarned(duration, rating) {
    const basePoints = Math.floor(duration * 2); // 2 puntos por minuto
    const ratingBonus = rating * 2; // Bonus por rating
    return basePoints + ratingBonus;
  }

  /**
   * UTILIDADES - Calcular tasa de completado
   */
  calculateCompletionRate(progress) {
    const completed = progress.routines_completed?.length || 0;
    const attempted = completed; // Por ahora, asumimos que completadas = intentadas
    return attempted > 0 ? Math.round((completed / attempted) * 100) : 0;
  }

  /**
   * UTILIDADES - Calcular nivel del usuario
   */
  calculateUserLevel(progress) {
    const points = progress.total_points || 0;
    return Math.floor(points / 100) + 1; // Cada 100 puntos = 1 nivel
  }

  /**
   * UTILIDADES - Progreso hacia siguiente nivel
   */
  calculateNextLevelProgress(progress) {
    const points = progress.total_points || 0;
    const currentLevelPoints = (this.calculateUserLevel(progress) - 1) * 100;
    const progressToNext = points - currentLevelPoints;
    return Math.round((progressToNext / 100) * 100); // Porcentaje hacia siguiente nivel
  }

  /**
   * ESTADÍSTICAS - Obtener estadísticas del usuario
   */
  async getUserStats() {
    try {
      const user = this.validateAuth();
      const progress = await this.getUserProgress();
      
      const completedRoutines = progress.routines_completed || [];
      const totalTime = completedRoutines.reduce((acc, routine) => acc + (routine.duration_actual || 0), 0);
      
      return {
        totalRoutinesCompleted: completedRoutines.length,
        totalTimeMinutes: totalTime,
        currentStreak: progress.current_streak || 0,
        totalPoints: progress.total_points || 0,
        currentLevel: progress.currentLevel || 1,
        averageRating: this.calculateAverageRating(completedRoutines),
        favoriteCategory: this.getMostFrequentCategory(completedRoutines),
        lastActivity: progress.last_activity
      };

    } catch (error) {
      console.error('❌ Error obteniendo estadísticas:', error);
      throw new Error(`Error cargando estadísticas: ${error.message}`);
    }
  }

  /**
   * UTILIDADES - Calcular rating promedio
   */
  calculateAverageRating(completedRoutines) {
    if (!completedRoutines.length) return 0;
    
    const totalRating = completedRoutines.reduce((acc, routine) => 
      acc + (routine.difficulty_rating || 0), 0);
    
    return Math.round((totalRating / completedRoutines.length) * 10) / 10;
  }

  /**
   * UTILIDADES - Obtener categoría más frecuente
   */
  getMostFrequentCategory(completedRoutines) {
    if (!completedRoutines.length) return null;
    
    // Por ahora devolvemos un placeholder
    // En el futuro, podríamos hacer join con las rutinas para obtener categorías
    return 'basic_obedience';
  }

  /**
   * CLEANUP - Limpiar cache y listeners
   */
  cleanup() {
    this.cache = {
      categories: null,
      lastCacheUpdate: null,
      cacheExpiryMinutes: 30
    };
    
    console.log('🧹 Cache del servicio limpiado');
  }
}

// Crear instancia singleton
const trainingFirestoreService = new TrainingFirestoreService();

export default trainingFirestoreService;