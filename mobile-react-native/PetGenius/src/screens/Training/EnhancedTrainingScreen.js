import React, { useState, useEffect, useCallback } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Modal,
  Alert,
  ActivityIndicator,
  RefreshControl,
  Animated,
  Dimensions,
  BackHandler
} from 'react-native';
import { useTranslation } from 'react-i18next';
import { SafeAreaView } from 'react-native-safe-area-context';
import LinearGradient from 'react-native-linear-gradient';

// Hooks y servicios
import { useTrainingData } from '../../hooks/useTrainingData';
import TrainingTimerNative from '../../native/TrainingTimerNative';

// Componentes
import ProgressBar from '../../components/ProgressBar';
import Badge from '../../components/Badge';
import TrainingItem from '../../components/TrainingItem';

// Constantes
const { width: SCREEN_WIDTH, height: SCREEN_HEIGHT } = Dimensions.get('window');
const CATEGORY_CARD_WIDTH = SCREEN_WIDTH * 0.25;

/**
 * Pantalla mejorada de entrenamiento con funcionalidades avanzadas:
 * - Integración con Firestore dinámico
 * - Timers nativos precisos
 * - Rutinas personalizadas con IA
 * - Modo offline con sincronización
 * - UX optimizada
 */
const EnhancedTrainingScreen = ({ navigation }) => {
  const { t } = useTranslation();
  
  // Hook de datos de entrenamiento
  const {
    categories,
    routines,
    userProgress,
    userStats,
    isLoading,
    isRefreshing,
    error,
    isOffline,
    activeSession,
    sessionStatus,
    getRoutinesByCategory,
    startRoutine,
    completeRoutine,
    pauseSession,
    resumeSession,
    cancelSession,
    refreshData,
    getProgressSummary,
    connectionStatus
  } = useTrainingData();

  // Estados locales
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [filteredRoutines, setFilteredRoutines] = useState([]);
  const [currentStep, setCurrentStep] = useState(0);
  const [sessionModal, setSessionModal] = useState(false);
  const [timerStatus, setTimerStatus] = useState({});
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState({
    difficulty: null,
    maxDuration: null,
    ageSuitable: null
  });
  
  // Animaciones
  const fadeAnim = useState(new Animated.Value(1))[0];
  const slideAnim = useState(new Animated.Value(0))[0];

  /**
   * Efectos de inicialización
   */
  useEffect(() => {
    // Configurar listeners del timer nativo
    setupTimerListeners();
    
    // Configurar handler de back button para modal
    const backHandler = BackHandler.addEventListener(
      'hardwareBackPress',
      handleBackPress
    );

    return () => {
      backHandler.remove();
      cleanupTimers();
    };
  }, []);

  useEffect(() => {
    // Animación de entrada
    Animated.timing(fadeAnim, {
      toValue: 1,
      duration: 300,
      useNativeDriver: true,
    }).start();
  }, [fadeAnim]);

  /**
   * Configurar listeners del timer nativo
   */
  const setupTimerListeners = () => {
    // Los listeners se configuran automáticamente en TrainingTimerNative
    console.log('📡 Timer listeners configurados');
  };

  /**
   * Manejo del botón atrás
   */
  const handleBackPress = () => {
    if (sessionModal && activeSession) {
      Alert.alert(
        'Pausar Entrenamiento',
        '¿Quieres pausar la sesión actual?',
        [
          { text: 'Continuar', style: 'cancel' },
          { 
            text: 'Pausar', 
            onPress: () => {
              pauseSession();
              setSessionModal(false);
            }
          }
        ]
      );
      return true;
    }
    return false;
  };

  /**
   * Cargar rutinas por categoría con filtros
   */
  const loadCategoryRoutines = useCallback(async (categoryId, appliedFilters = filters) => {
    try {
      setSelectedCategory(categoryId);
      
      // Mostrar loading
      Animated.timing(fadeAnim, {
        toValue: 0.5,
        duration: 200,
        useNativeDriver: true,
      }).start();

      const categoryRoutines = await getRoutinesByCategory(categoryId, appliedFilters);
      setFilteredRoutines(categoryRoutines);
      
      // Ocultar loading
      Animated.timing(fadeAnim, {
        toValue: 1,
        duration: 200,
        useNativeDriver: true,
      }).start();

      console.log(`📋 ${categoryRoutines.length} rutinas cargadas para ${categoryId}`);

    } catch (error) {
      console.error('❌ Error cargando rutinas:', error);
      Alert.alert('Error', 'No se pudieron cargar las rutinas');
    }
  }, [getRoutinesByCategory, filters, fadeAnim]);

  /**
   * Aplicar filtros
   */
  const applyFilters = useCallback((newFilters) => {
    setFilters(newFilters);
    if (selectedCategory) {
      loadCategoryRoutines(selectedCategory, newFilters);
    }
    setShowFilters(false);
  }, [selectedCategory, loadCategoryRoutines]);

  /**
   * Iniciar entrenamiento
   */
  const handleStartTraining = useCallback(async (routine) => {
    try {
      console.log(`🚀 Iniciando rutina: ${routine.title}`);
      
      const sessionId = await startRoutine(routine);
      setCurrentStep(0);
      setSessionModal(true);
      
      // Configurar primer timer si existe
      if (routine.steps && routine.steps.length > 0) {
        await setupStepTimer(routine.steps[0], 0);
      }
      
      // Animación de entrada del modal
      Animated.timing(slideAnim, {
        toValue: 1,
        duration: 300,
        useNativeDriver: true,
      }).start();

    } catch (error) {
      console.error('❌ Error iniciando entrenamiento:', error);
      Alert.alert('Error', `No se pudo iniciar: ${error.message}`);
    }
  }, [startRoutine, slideAnim]);

  /**
   * Configurar timer para paso específico
   */
  const setupStepTimer = useCallback(async (step, stepIndex) => {
    try {
      const stepId = `step_${stepIndex}`;
      const duration = step.duration_seconds || 60;
      
      await TrainingTimerNative.createTimer(stepId, duration, (event, data) => {
        handleTimerEvent(stepId, event, data, stepIndex);
      });
      
      await TrainingTimerNative.startTimer(stepId);
      console.log(`⏱️ Timer iniciado para paso ${stepIndex}: ${duration}s`);

    } catch (error) {
      console.error('❌ Error configurando timer:', error);
    }
  }, []);

  /**
   * Manejo de eventos del timer
   */
  const handleTimerEvent = useCallback((stepId, event, data, stepIndex) => {
    switch (event) {
      case 'tick':
        setTimerStatus(prevStatus => ({
          ...prevStatus,
          [stepId]: data
        }));
        break;
        
      case 'complete':
        handleStepComplete(stepIndex);
        break;
        
      case 'paused':
        console.log(`⏸️ Timer pausado: ${stepId}`);
        break;
        
      case 'resumed':
        console.log(`▶️ Timer reanudado: ${stepId}`);
        break;
        
      case 'error':
        console.error(`❌ Error en timer ${stepId}:`, data);
        break;
    }
  }, []);

  /**
   * Completar paso actual
   */
  const handleStepComplete = useCallback(async (stepIndex) => {
    if (!activeSession) return;

    const { routine } = activeSession;
    const nextStep = stepIndex + 1;
    
    if (nextStep < routine.steps.length) {
      // Continuar al siguiente paso
      setCurrentStep(nextStep);
      await setupStepTimer(routine.steps[nextStep], nextStep);
    } else {
      // Completar rutina completa
      await handleCompleteTraining();
    }
  }, [activeSession, setupStepTimer]);

  /**
   * Completar entrenamiento completo
   */
  const handleCompleteTraining = useCallback(async () => {
    if (!activeSession) return;

    try {
      const duration = Math.floor((Date.now() - activeSession.startTime) / 1000 / 60);
      
      await completeRoutine(
        activeSession.id,
        duration,
        5, // Rating default
        'Completado exitosamente'
      );
      
      // Limpiar estado
      await cleanupSession();
      
    } catch (error) {
      console.error('❌ Error completando rutina:', error);
      Alert.alert('Error', `No se pudo completar: ${error.message}`);
    }
  }, [activeSession, completeRoutine]);

  /**
   * Limpiar sesión y timers
   */
  const cleanupSession = useCallback(async () => {
    try {
      await TrainingTimerNative.stopAllTimers();
      setSessionModal(false);
      setCurrentStep(0);
      setTimerStatus({});
      
      // Animación de salida
      Animated.timing(slideAnim, {
        toValue: 0,
        duration: 300,
        useNativeDriver: true,
      }).start();

    } catch (error) {
      console.error('❌ Error en cleanup:', error);
    }
  }, [slideAnim]);

  /**
   * Cleanup al desmontar
   */
  const cleanupTimers = useCallback(() => {
    TrainingTimerNative.stopAllTimers().catch(console.error);
  }, []);

  /**
   * Renderizar header con estado de conexión
   */
  const renderHeader = () => (
    <View style={styles.header}>
      <Text style={styles.headerTitle}>
        {t('training.enhancedTitle', 'Entrenamientos Dinámicos')}
      </Text>
      
      {/* Indicador de conexión */}
      <View style={[
        styles.connectionIndicator,
        { backgroundColor: isOffline ? '#FF9800' : '#4CAF50' }
      ]}>
        <Text style={styles.connectionText}>
          {isOffline ? '📱 Offline' : '🌐 Online'}
        </Text>
      </View>
    </View>
  );

  /**
   * Renderizar resumen de progreso
   */
  const renderProgressSummary = () => {
    const summary = getProgressSummary();
    
    return (
      <LinearGradient
        colors={['#667eea', '#764ba2']}
        style={styles.progressCard}
      >
        <Text style={styles.progressTitle}>
          {t('training.yourProgress', 'Tu Progreso')}
        </Text>
        
        <View style={styles.progressStats}>
          <View style={styles.progressStat}>
            <Text style={styles.progressStatNumber}>{summary.routinesCompleted}</Text>
            <Text style={styles.progressStatLabel}>Completadas</Text>
          </View>
          
          <View style={styles.progressStat}>
            <Text style={styles.progressStatNumber}>Nv. {summary.currentLevel}</Text>
            <Text style={styles.progressStatLabel}>Nivel</Text>
          </View>
          
          <View style={styles.progressStat}>
            <Text style={styles.progressStatNumber}>{summary.currentStreak}</Text>
            <Text style={styles.progressStatLabel}>Días seguidos</Text>
          </View>
          
          <View style={styles.progressStat}>
            <Text style={styles.progressStatNumber}>{summary.totalPoints}</Text>
            <Text style={styles.progressStatLabel}>Puntos</Text>
          </View>
        </View>
        
        {/* Progreso hacia siguiente nivel */}
        <View style={styles.levelProgress}>
          <Text style={styles.levelProgressText}>
            Progreso al Nivel {summary.currentLevel + 1}
          </Text>
          <ProgressBar 
            current={summary.nextLevelProgress} 
            total={100}
            color="#ffffff"
            style={styles.levelProgressBar}
          />
        </View>

        {/* Badges */}
        {summary.badgesCount > 0 && (
          <View style={styles.badgesContainer}>
            <Text style={styles.badgesTitle}>🏆 {summary.badgesCount} Logros</Text>
          </View>
        )}
      </LinearGradient>
    );
  };

  /**
   * Renderizar categorías
   */
  const renderCategories = () => (
    <View style={styles.categoriesSection}>
      <View style={styles.sectionHeader}>
        <Text style={styles.sectionTitle}>
          {t('training.categories', 'Categorías')}
        </Text>
        <TouchableOpacity 
          style={styles.filtersButton}
          onPress={() => setShowFilters(true)}
        >
          <Text style={styles.filtersButtonText}>🔍 Filtros</Text>
        </TouchableOpacity>
      </View>
      
      <ScrollView 
        horizontal 
        showsHorizontalScrollIndicator={false}
        contentContainerStyle={styles.categoriesContainer}
      >
        {categories.map((category, index) => (
          <TouchableOpacity
            key={category.id}
            style={[
              styles.categoryCard,
              selectedCategory === category.id && styles.selectedCategoryCard,
              { 
                transform: [{ 
                  scale: selectedCategory === category.id ? 1.05 : 1 
                }] 
              }
            ]}
            onPress={() => loadCategoryRoutines(category.id)}
            activeOpacity={0.8}
          >
            <Text style={styles.categoryIcon}>{category.icon}</Text>
            <Text style={[
              styles.categoryName,
              selectedCategory === category.id && styles.selectedCategoryName
            ]}>
              {category.displayName || category.name}
            </Text>
            <Text style={styles.categoryDescription}>
              {category.displayDescription || category.description}
            </Text>
          </TouchableOpacity>
        ))}
      </ScrollView>
    </View>
  );

  /**
   * Renderizar rutinas filtradas
   */
  const renderRoutines = () => (
    <Animated.View style={[styles.routinesSection, { opacity: fadeAnim }]}>
      <Text style={styles.sectionTitle}>
        {selectedCategory 
          ? `Rutinas de ${categories.find(c => c.id === selectedCategory)?.name || 'Categoría'}`
          : 'Todas las Rutinas'
        }
      </Text>
      
      {filteredRoutines.length === 0 && selectedCategory ? (
        <View style={styles.emptyState}>
          <Text style={styles.emptyStateText}>
            {isOffline 
              ? '📱 Sin rutinas offline para esta categoría'
              : '🔍 No se encontraron rutinas con estos filtros'
            }
          </Text>
        </View>
      ) : (
        <View style={styles.routinesGrid}>
          {(selectedCategory ? filteredRoutines : routines.slice(0, 6)).map((routine) => (
            <TrainingItem
              key={routine.id}
              routine={routine}
              onStart={() => handleStartTraining(routine)}
              isEnhanced={true}
              isOffline={isOffline}
              style={styles.routineItem}
            />
          ))}
        </View>
      )}
    </Animated.View>
  );

  /**
   * Renderizar modal de sesión activa
   */
  const renderSessionModal = () => (
    <Modal
      visible={sessionModal}
      animationType="slide"
      presentationStyle="fullScreen"
      onRequestClose={() => {
        if (activeSession) {
          Alert.alert(
            'Pausar Entrenamiento',
            '¿Quieres pausar esta sesión?',
            [
              { text: 'Continuar', style: 'cancel' },
              { text: 'Pausar', onPress: () => {
                pauseSession();
                setSessionModal(false);
              }}
            ]
          );
        }
      }}
    >
      <SafeAreaView style={styles.sessionContainer}>
        {activeSession && (
          <Animated.View style={[
            styles.sessionContent,
            { 
              transform: [{ 
                translateY: slideAnim.interpolate({
                  inputRange: [0, 1],
                  outputRange: [SCREEN_HEIGHT, 0]
                })
              }] 
            }
          ]}>
            {/* Header de la sesión */}
            <LinearGradient
              colors={['#4CAF50', '#45a049']}
              style={styles.sessionHeader}
            >
              <Text style={styles.routineTitle}>
                {activeSession.routine.title}
              </Text>
              <Text style={styles.routineCategory}>
                {activeSession.routine.category || 'Entrenamiento'}
              </Text>
            </LinearGradient>

            {/* Progreso de pasos */}
            <View style={styles.stepProgressContainer}>
              <Text style={styles.stepCounter}>
                Paso {currentStep + 1} de {activeSession.routine.steps?.length || 0}
              </Text>
              <ProgressBar 
                current={currentStep + 1} 
                total={activeSession.routine.steps?.length || 1}
                style={styles.stepProgressBar}
              />
            </View>

            {/* Paso actual */}
            <ScrollView style={styles.currentStepContainer}>
              {activeSession.routine.steps && activeSession.routine.steps[currentStep] && (
                <View style={styles.currentStep}>
                  <Text style={styles.stepTitle}>
                    {activeSession.routine.steps[currentStep].displayTitle || 
                     activeSession.routine.steps[currentStep].title}
                  </Text>
                  <Text style={styles.stepDescription}>
                    {activeSession.routine.steps[currentStep].displayDescription || 
                     activeSession.routine.steps[currentStep].description}
                  </Text>

                  {/* Tips del paso */}
                  {activeSession.routine.steps[currentStep].displayTips?.length > 0 && (
                    <View style={styles.tipsContainer}>
                      <Text style={styles.tipsTitle}>💡 Tips:</Text>
                      {activeSession.routine.steps[currentStep].displayTips.map((tip, index) => (
                        <Text key={index} style={styles.tipText}>• {tip}</Text>
                      ))}
                    </View>
                  )}

                  {/* Timer nativo */}
                  {timerStatus[`step_${currentStep}`] && (
                    <View style={styles.timerContainer}>
                      <Text style={styles.timerText}>
                        {Math.floor(timerStatus[`step_${currentStep}`].remainingTimeSeconds / 60)}:
                        {String(timerStatus[`step_${currentStep}`].remainingTimeSeconds % 60).padStart(2, '0')}
                      </Text>
                      <ProgressBar 
                        current={timerStatus[`step_${currentStep}`].progressPercentage}
                        total={100}
                        color="#4CAF50"
                        style={styles.timerProgressBar}
                      />
                    </View>
                  )}
                </View>
              )}
            </ScrollView>

            {/* Controles de sesión */}
            <View style={styles.sessionControls}>
              <TouchableOpacity
                style={[styles.controlButton, styles.pauseButton]}
                onPress={sessionStatus === 'active' ? pauseSession : resumeSession}
              >
                <Text style={styles.controlButtonText}>
                  {sessionStatus === 'active' ? '⏸️ Pausar' : '▶️ Reanudar'}
                </Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                style={[styles.controlButton, styles.skipButton]}
                onPress={() => handleStepComplete(currentStep)}
              >
                <Text style={styles.controlButtonText}>⏭️ Siguiente</Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                style={[styles.controlButton, styles.stopButton]}
                onPress={cancelSession}
              >
                <Text style={styles.controlButtonText}>⏹️ Parar</Text>
              </TouchableOpacity>
            </View>
          </Animated.View>
        )}
      </SafeAreaView>
    </Modal>
  );

  /**
   * Renderizar modal de filtros
   */
  const renderFiltersModal = () => (
    <Modal
      visible={showFilters}
      animationType="slide"
      transparent={true}
    >
      <View style={styles.filtersModalContainer}>
        <View style={styles.filtersModalContent}>
          <Text style={styles.filtersModalTitle}>Filtrar Rutinas</Text>
          
          {/* Filtros aquí - implementar según necesidades */}
          <TouchableOpacity
            style={styles.applyFiltersButton}
            onPress={() => applyFilters(filters)}
          >
            <Text style={styles.applyFiltersButtonText}>Aplicar Filtros</Text>
          </TouchableOpacity>
          
          <TouchableOpacity
            style={styles.cancelFiltersButton}
            onPress={() => setShowFilters(false)}
          >
            <Text style={styles.cancelFiltersButtonText}>Cancelar</Text>
          </TouchableOpacity>
        </View>
      </View>
    </Modal>
  );

  // Loading state
  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#4CAF50" />
        <Text style={styles.loadingText}>
          {isOffline ? 'Cargando datos offline...' : 'Cargando entrenamientos...'}
        </Text>
      </View>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView 
        style={styles.scrollContainer}
        refreshControl={
          <RefreshControl
            refreshing={isRefreshing}
            onRefresh={refreshData}
            colors={['#4CAF50']}
          />
        }
      >
        {/* Header */}
        {renderHeader()}
        
        {/* Error banner */}
        {error && (
          <View style={styles.errorBanner}>
            <Text style={styles.errorText}>⚠️ {error}</Text>
          </View>
        )}
        
        {/* Progreso del usuario */}
        {renderProgressSummary()}
        
        {/* Categorías */}
        {renderCategories()}
        
        {/* Rutinas */}
        {renderRoutines()}
      </ScrollView>

      {/* Modal de sesión */}
      {renderSessionModal()}
      
      {/* Modal de filtros */}
      {renderFiltersModal()}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f8f9fa',
  },
  scrollContainer: {
    flex: 1,
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#f8f9fa',
  },
  loadingText: {
    marginTop: 16,
    fontSize: 16,
    color: '#666',
    textAlign: 'center',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 20,
    backgroundColor: 'white',
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  headerTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
  },
  connectionIndicator: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 15,
  },
  connectionText: {
    fontSize: 12,
    color: 'white',
    fontWeight: '600',
  },
  errorBanner: {
    backgroundColor: '#ffebee',
    padding: 12,
    margin: 16,
    borderRadius: 8,
    borderLeftWidth: 4,
    borderLeftColor: '#f44336',
  },
  errorText: {
    color: '#c62828',
    fontSize: 14,
  },
  progressCard: {
    margin: 16,
    padding: 20,
    borderRadius: 16,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 8,
  },
  progressTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: 'white',
    marginBottom: 16,
  },
  progressStats: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginBottom: 20,
  },
  progressStat: {
    alignItems: 'center',
  },
  progressStatNumber: {
    fontSize: 24,
    fontWeight: 'bold',
    color: 'white',
  },
  progressStatLabel: {
    fontSize: 12,
    color: 'rgba(255,255,255,0.8)',
    marginTop: 4,
  },
  levelProgress: {
    marginBottom: 12,
  },
  levelProgressText: {
    fontSize: 14,
    color: 'rgba(255,255,255,0.9)',
    marginBottom: 8,
  },
  levelProgressBar: {
    height: 8,
    borderRadius: 4,
    backgroundColor: 'rgba(255,255,255,0.3)',
  },
  badgesContainer: {
    alignItems: 'center',
  },
  badgesTitle: {
    fontSize: 16,
    color: 'white',
    fontWeight: '600',
  },
  categoriesSection: {
    marginBottom: 24,
  },
  sectionHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 20,
    marginBottom: 16,
  },
  sectionTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#333',
  },
  filtersButton: {
    backgroundColor: '#e3f2fd',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 12,
  },
  filtersButtonText: {
    fontSize: 12,
    color: '#1976d2',
    fontWeight: '600',
  },
  categoriesContainer: {
    paddingHorizontal: 16,
  },
  categoryCard: {
    width: CATEGORY_CARD_WIDTH,
    alignItems: 'center',
    padding: 16,
    marginHorizontal: 8,
    backgroundColor: 'white',
    borderRadius: 16,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
  },
  selectedCategoryCard: {
    backgroundColor: '#e8f5e8',
    borderWidth: 2,
    borderColor: '#4CAF50',
  },
  categoryIcon: {
    fontSize: 32,
    marginBottom: 8,
  },
  categoryName: {
    fontSize: 12,
    fontWeight: '600',
    textAlign: 'center',
    color: '#333',
    marginBottom: 4,
  },
  selectedCategoryName: {
    color: '#4CAF50',
  },
  categoryDescription: {
    fontSize: 10,
    textAlign: 'center',
    color: '#666',
    lineHeight: 12,
  },
  routinesSection: {
    paddingHorizontal: 16,
    marginBottom: 24,
  },
  emptyState: {
    alignItems: 'center',
    padding: 40,
  },
  emptyStateText: {
    fontSize: 16,
    color: '#666',
    textAlign: 'center',
    lineHeight: 24,
  },
  routinesGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  routineItem: {
    width: '48%',
    marginBottom: 16,
  },
  
  // Session Modal Styles
  sessionContainer: {
    flex: 1,
    backgroundColor: '#f8f9fa',
  },
  sessionContent: {
    flex: 1,
  },
  sessionHeader: {
    padding: 24,
    alignItems: 'center',
  },
  routineTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: 'white',
    textAlign: 'center',
    marginBottom: 8,
  },
  routineCategory: {
    fontSize: 16,
    color: 'rgba(255,255,255,0.8)',
  },
  stepProgressContainer: {
    padding: 20,
    backgroundColor: 'white',
  },
  stepCounter: {
    fontSize: 16,
    textAlign: 'center',
    marginBottom: 12,
    color: '#666',
  },
  stepProgressBar: {
    height: 8,
    borderRadius: 4,
  },
  currentStepContainer: {
    flex: 1,
    padding: 20,
  },
  currentStep: {
    alignItems: 'center',
  },
  stepTitle: {
    fontSize: 22,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 20,
    color: '#333',
  },
  stepDescription: {
    fontSize: 16,
    textAlign: 'center',
    lineHeight: 24,
    color: '#666',
    marginBottom: 24,
  },
  tipsContainer: {
    backgroundColor: '#f0f8ff',
    padding: 16,
    borderRadius: 12,
    marginBottom: 24,
    width: '100%',
  },
  tipsTitle: {
    fontSize: 16,
    fontWeight: '600',
    marginBottom: 8,
    color: '#1976d2',
  },
  tipText: {
    fontSize: 14,
    lineHeight: 20,
    color: '#424242',
    marginBottom: 4,
  },
  timerContainer: {
    alignItems: 'center',
    backgroundColor: 'white',
    padding: 24,
    borderRadius: 16,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 8,
    width: '100%',
  },
  timerText: {
    fontSize: 48,
    fontWeight: 'bold',
    color: '#4CAF50',
    marginBottom: 16,
  },
  timerProgressBar: {
    width: '100%',
    height: 12,
    borderRadius: 6,
  },
  sessionControls: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    padding: 20,
    backgroundColor: 'white',
    borderTopWidth: 1,
    borderTopColor: '#e0e0e0',
  },
  controlButton: {
    flex: 1,
    paddingVertical: 16,
    borderRadius: 12,
    alignItems: 'center',
    marginHorizontal: 8,
  },
  pauseButton: {
    backgroundColor: '#FF9800',
  },
  skipButton: {
    backgroundColor: '#4CAF50',
  },
  stopButton: {
    backgroundColor: '#f44336',
  },
  controlButtonText: {
    fontSize: 16,
    fontWeight: '600',
    color: 'white',
  },
  
  // Filters Modal Styles
  filtersModalContainer: {
    flex: 1,
    justifyContent: 'flex-end',
    backgroundColor: 'rgba(0,0,0,0.5)',
  },
  filtersModalContent: {
    backgroundColor: 'white',
    borderTopLeftRadius: 20,
    borderTopRightRadius: 20,
    padding: 24,
    minHeight: 300,
  },
  filtersModalTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 24,
    color: '#333',
  },
  applyFiltersButton: {
    backgroundColor: '#4CAF50',
    paddingVertical: 16,
    borderRadius: 12,
    alignItems: 'center',
    marginBottom: 12,
  },
  applyFiltersButtonText: {
    fontSize: 16,
    fontWeight: '600',
    color: 'white',
  },
  cancelFiltersButton: {
    backgroundColor: '#f5f5f5',
    paddingVertical: 16,
    borderRadius: 12,
    alignItems: 'center',
  },
  cancelFiltersButtonText: {
    fontSize: 16,
    color: '#666',
  },
});

export default EnhancedTrainingScreen;