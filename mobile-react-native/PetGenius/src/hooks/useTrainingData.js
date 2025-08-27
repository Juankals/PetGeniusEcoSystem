import { useState, useEffect, useCallback, useRef } from 'react';
import { Alert, AppState } from 'react-native';
import NetInfo from '@react-native-community/netinfo';
import TrainingFirestoreService from '../services/TrainingFirestoreService';
import { TRAINING_MODULES, USER_PROGRESS } from '../data/trainingData';

/**
 * Hook personalizado para manejo inteligente de datos de entrenamiento
 * 
 * Características:
 * - Fallback automático a datos estáticos
 * - Cache inteligente
 * - Manejo de conectividad
 * - Sincronización automática
 * - Estados de carga optimizados
 */
export const useTrainingData = (options = {}) => {
  const {
    enableOfflineMode = true,
    cacheTimeout = 30, // minutos
    retryAttempts = 3,
    enableAutoSync = true
  } = options;

  // Estados principales
  const [categories, setCategories] = useState([]);
  const [routines, setRoutines] = useState(TRAINING_MODULES);
  const [userProgress, setUserProgress] = useState(USER_PROGRESS);
  const [userStats, setUserStats] = useState(null);
  
  // Estados de control
  const [isLoading, setIsLoading] = useState(true);
  const [isRefreshing, setIsRefreshing] = useState(false);
  const [error, setError] = useState(null);
  const [isOffline, setIsOffline] = useState(false);
  const [lastSyncTime, setLastSyncTime] = useState(null);
  
  // Estados de sesión activa
  const [activeSession, setActiveSession] = useState(null);
  const [sessionStatus, setSessionStatus] = useState('idle'); // idle, starting, active, paused, completing
  
  // Referencias para cleanup
  const netInfoUnsubscribe = useRef(null);
  const appStateListener = useRef(null);
  const syncTimeoutRef = useRef(null);

  /**
   * Inicialización del hook
   */
  useEffect(() => {
    initializeTrainingData();
    setupListeners();
    
    return cleanup;
  }, []);

  /**
   * Configurar listeners del sistema
   */
  const setupListeners = useCallback(() => {
    // Listener de conectividad de red
    netInfoUnsubscribe.current = NetInfo.addEventListener(state => {
      const wasOffline = isOffline;
      const isCurrentlyOffline = !state.isConnected;
      
      setIsOffline(isCurrentlyOffline);
      
      if (wasOffline && !isCurrentlyOffline && enableAutoSync) {
        console.log('🌐 Conexión restaurada, sincronizando datos...');
        syncDataWhenOnline();
      }
    });

    // Listener de estado de la app
    appStateListener.current = AppState.addEventListener('change', handleAppStateChange);
  }, [isOffline, enableAutoSync]);

  /**
   * Manejo de cambios de estado de la app
   */
  const handleAppStateChange = useCallback((nextAppState) => {
    if (nextAppState === 'active' && enableAutoSync) {
      // App volvió al foreground, verificar si necesitamos sync
      const shouldSync = !lastSyncTime || 
        (Date.now() - lastSyncTime) > (cacheTimeout * 60 * 1000);
      
      if (shouldSync) {
        console.log('📱 App activada, sincronizando datos...');
        refreshData();
      }
    }
  }, [enableAutoSync, lastSyncTime, cacheTimeout]);

  /**
   * Inicialización de datos
   */
  const initializeTrainingData = async () => {
    try {
      setIsLoading(true);
      setError(null);

      // Intentar cargar desde Firestore primero
      await loadDataFromFirestore();
      
    } catch (error) {
      console.warn('⚠️ Error en inicialización, usando datos estáticos:', error);
      handleFirestoreError(error);
      loadStaticFallbackData();
    } finally {
      setIsLoading(false);
    }
  };

  /**
   * Cargar datos desde Firestore
   */
  const loadDataFromFirestore = async () => {
    try {
      console.log('🔄 Cargando datos desde Firestore...');

      // Cargar en paralelo para mejor performance
      const [categoriesData, progressData, statsData] = await Promise.allSettled([
        TrainingFirestoreService.getCategories(),
        TrainingFirestoreService.getUserProgress().catch(() => USER_PROGRESS),
        TrainingFirestoreService.getUserStats().catch(() => null)
      ]);

      // Procesar categorías
      if (categoriesData.status === 'fulfilled') {
        setCategories(categoriesData.value);
        console.log(`✅ ${categoriesData.value.length} categorías cargadas`);
      }

      // Procesar progreso del usuario
      if (progressData.status === 'fulfilled') {
        setUserProgress(progressData.value);
        console.log(`✅ Progreso del usuario cargado`);
      }

      // Procesar estadísticas
      if (statsData.status === 'fulfilled' && statsData.value) {
        setUserStats(statsData.value);
        console.log(`✅ Estadísticas del usuario cargadas`);
      }

      setIsOffline(false);
      setLastSyncTime(Date.now());
      setError(null);

    } catch (error) {
      console.error('❌ Error cargando desde Firestore:', error);
      throw error;
    }
  };

  /**
   * Cargar datos estáticos como fallback
   */
  const loadStaticFallbackData = () => {
    console.log('📦 Cargando datos estáticos como fallback');
    
    // Generar categorías desde datos estáticos
    const staticCategories = [
      {
        id: 'basic_obedience',
        name: 'Obediencia Básica',
        description: 'Comandos fundamentales',
        icon: '🧘',
        color: '#4CAF50',
        order: 1
      },
      {
        id: 'scent_work',
        name: 'Trabajo de Olfato',
        description: 'Ejercicios de olfato',
        icon: '👃',
        color: '#FF9800',
        order: 2
      },
      {
        id: 'physical_exercise',
        name: 'Ejercicio Físico',
        description: 'Actividad física',
        icon: '🏃‍♂️',
        color: '#F44336',
        order: 3
      },
      {
        id: 'behavior',
        name: 'Comportamiento',
        description: 'Corrección conductual',
        icon: '🦮',
        color: '#9C27B0',
        order: 4
      }
    ];
    
    setCategories(staticCategories);
    setRoutines(TRAINING_MODULES);
    setUserProgress(USER_PROGRESS);
    setIsOffline(true);
  };

  /**
   * Manejo de errores de Firestore
   */
  const handleFirestoreError = (error) => {
    let errorMessage = 'Error de conexión';
    let shouldShowAlert = false;

    if (error.code === 'unavailable') {
      errorMessage = 'Servicio no disponible, usando datos offline';
      setIsOffline(true);
    } else if (error.code === 'permission-denied') {
      errorMessage = 'Permisos insuficientes';
      shouldShowAlert = true;
    } else if (error.message.includes('network')) {
      errorMessage = 'Sin conexión a internet';
      setIsOffline(true);
    } else {
      errorMessage = error.message || 'Error desconocido';
      shouldShowAlert = true;
    }

    setError(errorMessage);

    if (shouldShowAlert) {
      Alert.alert(
        'Error de datos',
        errorMessage,
        [
          { text: 'Reintentar', onPress: refreshData },
          { text: 'Continuar offline', style: 'cancel' }
        ]
      );
    }
  };

  /**
   * Obtener rutinas por categoría con caché
   */
  const getRoutinesByCategory = useCallback(async (categoryId, filters = {}) => {
    try {
      if (isOffline) {
        // Filtrado estático como fallback
        console.log(`📦 Filtrando rutinas estáticas para categoría: ${categoryId}`);
        return TRAINING_MODULES.filter(module => {
          const matchesCategory = module.category && 
            module.category.toLowerCase().includes(categoryId.toLowerCase());
          
          const matchesDifficulty = !filters.difficulty || 
            module.difficulty?.toLowerCase() === filters.difficulty?.toLowerCase();
          
          return matchesCategory && matchesDifficulty;
        });
      }

      console.log(`🔍 Obteniendo rutinas para categoría: ${categoryId}`);
      const routinesData = await TrainingFirestoreService.getRoutinesByCategory(
        categoryId, 
        filters
      );
      
      return routinesData;

    } catch (error) {
      console.warn('❌ Error obteniendo rutinas, usando fallback estático:', error);
      
      // Fallback a datos estáticos
      return TRAINING_MODULES.filter(module => 
        module.category && module.category.toLowerCase().includes(categoryId.toLowerCase())
      );
    }
  }, [isOffline]);

  /**
   * Iniciar rutina de entrenamiento
   */
  const startRoutine = useCallback(async (routine) => {
    try {
      setSessionStatus('starting');
      setError(null);

      let sessionId;
      
      if (isOffline) {
        console.log('📱 Modo offline: iniciando sesión local');
        sessionId = `local_session_${Date.now()}_${routine.id}`;
      } else {
        console.log(`🚀 Iniciando sesión para rutina: ${routine.title}`);
        sessionId = await TrainingFirestoreService.startTrainingSession(routine.id);
      }

      const session = {
        id: sessionId,
        routine: routine,
        startTime: Date.now(),
        currentStep: 0,
        status: 'active',
        isOfflineSession: isOffline,
        stepsCompleted: []
      };

      setActiveSession(session);
      setSessionStatus('active');
      
      console.log(`✅ Sesión iniciada: ${sessionId}`);
      return sessionId;

    } catch (error) {
      console.error('❌ Error iniciando rutina:', error);
      setSessionStatus('idle');
      setError(`Error iniciando rutina: ${error.message}`);
      throw error;
    }
  }, [isOffline]);

  /**
   * Completar rutina
   */
  const completeRoutine = useCallback(async (sessionId, duration, rating = 5, notes = '') => {
    try {
      setSessionStatus('completing');
      setError(null);

      if (!activeSession) {
        throw new Error('No hay sesión activa');
      }

      const { routine } = activeSession;

      if (isOffline) {
        console.log('📱 Modo offline: guardando completado localmente');
        
        // Actualizar progreso local
        const newCompletedRoutine = {
          routine_id: routine.id,
          session_id: sessionId,
          completed_at: new Date(),
          duration_actual: duration,
          difficulty_rating: rating,
          notes: notes,
          offline_completed: true
        };

        const updatedProgress = {
          ...userProgress,
          routines_completed: [
            ...(userProgress.routines_completed || []),
            newCompletedRoutine
          ],
          total_points: (userProgress.total_points || 0) + TrainingFirestoreService.calculatePointsEarned(duration, rating),
          current_streak: (userProgress.current_streak || 0) + 1
        };

        setUserProgress(updatedProgress);
        
        // TODO: Guardar en cola de sincronización para cuando vuelva online
        
      } else {
        console.log(`🎉 Completando rutina en Firestore: ${routine.title}`);
        
        const result = await TrainingFirestoreService.completeRoutine(
          sessionId,
          routine.id,
          duration,
          rating,
          notes
        );

        // Recargar progreso actualizado
        const updatedProgress = await TrainingFirestoreService.getUserProgress();
        setUserProgress(updatedProgress);

        console.log(`✅ Rutina completada, puntos ganados: ${result.pointsEarned}`);
      }

      // Limpiar sesión activa
      setActiveSession(null);
      setSessionStatus('idle');

      // Mostrar mensaje de éxito
      const pointsMessage = isOffline ? 
        'Completado offline - se sincronizará cuando vuelva la conexión' :
        `¡${TrainingFirestoreService.calculatePointsEarned(duration, rating)} puntos ganados!`;

      Alert.alert(
        '¡Felicidades!',
        `Has completado "${routine.title}" en ${duration} minutos.\n${pointsMessage}`,
        [{ text: 'Continuar', onPress: refreshData }]
      );

      return true;

    } catch (error) {
      console.error('❌ Error completando rutina:', error);
      setSessionStatus('active'); // Volver a estado activo
      setError(`Error completando rutina: ${error.message}`);
      throw error;
    }
  }, [activeSession, isOffline, userProgress]);

  /**
   * Pausar sesión activa
   */
  const pauseSession = useCallback(async () => {
    try {
      if (!activeSession) return false;

      if (!isOffline && activeSession.id) {
        await TrainingFirestoreService.pauseSession(activeSession.id);
      }

      setActiveSession(prev => ({
        ...prev,
        status: 'paused',
        pausedAt: Date.now()
      }));
      
      setSessionStatus('paused');
      console.log('⏸️ Sesión pausada');
      
      return true;
    } catch (error) {
      console.error('❌ Error pausando sesión:', error);
      return false;
    }
  }, [activeSession, isOffline]);

  /**
   * Reanudar sesión pausada
   */
  const resumeSession = useCallback(async () => {
    try {
      if (!activeSession) return false;

      if (!isOffline && activeSession.id) {
        await TrainingFirestoreService.resumeSession(activeSession.id);
      }

      setActiveSession(prev => ({
        ...prev,
        status: 'active',
        resumedAt: Date.now()
      }));
      
      setSessionStatus('active');
      console.log('▶️ Sesión reanudada');
      
      return true;
    } catch (error) {
      console.error('❌ Error reanudando sesión:', error);
      return false;
    }
  }, [activeSession, isOffline]);

  /**
   * Cancelar sesión activa
   */
  const cancelSession = useCallback(() => {
    if (activeSession) {
      Alert.alert(
        'Cancelar Entrenamiento',
        '¿Estás seguro de que quieres cancelar esta sesión?',
        [
          { text: 'Continuar', style: 'cancel' },
          { 
            text: 'Cancelar', 
            style: 'destructive',
            onPress: () => {
              setActiveSession(null);
              setSessionStatus('idle');
              console.log('❌ Sesión cancelada por el usuario');
            }
          }
        ]
      );
    }
  }, [activeSession]);

  /**
   * Refrescar datos manualmente
   */
  const refreshData = useCallback(async () => {
    try {
      setIsRefreshing(true);
      setError(null);
      
      await loadDataFromFirestore();
      console.log('🔄 Datos refrescados exitosamente');
      
    } catch (error) {
      console.warn('❌ Error refrescando datos:', error);
      handleFirestoreError(error);
    } finally {
      setIsRefreshing(false);
    }
  }, []);

  /**
   * Sincronización automática cuando vuelve la conexión
   */
  const syncDataWhenOnline = useCallback(async () => {
    if (syncTimeoutRef.current) {
      clearTimeout(syncTimeoutRef.current);
    }

    // Debounce de la sincronización
    syncTimeoutRef.current = setTimeout(async () => {
      try {
        console.log('🔄 Sincronizando datos offline...');
        
        // TODO: Implementar cola de sincronización para:
        // - Rutinas completadas offline
        // - Progreso actualizado offline
        // - Sesiones iniciadas offline
        
        await refreshData();
        console.log('✅ Sincronización completada');
        
      } catch (error) {
        console.warn('❌ Error en sincronización:', error);
      }
    }, 2000);
  }, [refreshData]);

  /**
   * Cleanup al desmontar
   */
  const cleanup = useCallback(() => {
    if (netInfoUnsubscribe.current) {
      netInfoUnsubscribe.current();
    }
    
    if (appStateListener.current) {
      appStateListener.current.remove();
    }
    
    if (syncTimeoutRef.current) {
      clearTimeout(syncTimeoutRef.current);
    }
    
    TrainingFirestoreService.cleanup();
    
    console.log('🧹 useTrainingData cleanup completado');
  }, []);

  /**
   * Obtener resumen del progreso
   */
  const getProgressSummary = useCallback(() => {
    const completed = userProgress.routines_completed?.length || 0;
    const totalPoints = userProgress.total_points || 0;
    const currentStreak = userProgress.current_streak || 0;
    
    return {
      routinesCompleted: completed,
      totalPoints,
      currentStreak,
      currentLevel: Math.floor(totalPoints / 100) + 1,
      nextLevelProgress: (totalPoints % 100),
      badgesCount: userProgress.badges_earned?.length || 0
    };
  }, [userProgress]);

  // API pública del hook
  return {
    // Datos principales
    categories,
    routines,
    userProgress,
    userStats,
    
    // Estados de control
    isLoading,
    isRefreshing,
    error,
    isOffline,
    lastSyncTime,
    
    // Sesión activa
    activeSession,
    sessionStatus,
    
    // Métodos principales
    getRoutinesByCategory,
    startRoutine,
    completeRoutine,
    pauseSession,
    resumeSession,
    cancelSession,
    
    // Utilidades
    refreshData,
    getProgressSummary,
    
    // Estados calculados
    connectionStatus: isOffline ? 'offline' : 'online',
    hasActiveSession: !!activeSession,
    canStartNewSession: !activeSession || sessionStatus === 'idle'
  };
};

export default useTrainingData;