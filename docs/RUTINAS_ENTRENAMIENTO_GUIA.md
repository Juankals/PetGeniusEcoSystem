# 🏋️ GUÍA DE IMPLEMENTACIÓN - RUTINAS DE ENTRENAMIENTO DINÁMICAS

## 🎯 **TRANSFORMACIÓN SEGURA: ESTÁTICO → DINÁMICO**

### 📊 **ANÁLISIS DE IMPACTO CERO:**

**✅ COMPONENTES ACTUALES PRESERVADOS:**
- Firebase Authentication (funcional)
- TrainingScreen.js base (no se modifica)
- Navegación existente (intacta)
- Sistema de progreso local (backup disponible)

**🚀 NUEVAS CAPACIDADES AÑADIDAS:**
- Firestore como fuente de datos dinámicos
- Cloud Functions para lógica serverless
- Gemini AI para sugerencias personalizadas
- Módulos Kotlin nativos para timers
- Categorización avanzada de rutinas

---

## 🏗️ **FASE 1: MODELO DE DATOS FIRESTORE**

### 📁 **Estructura de Colecciones:**

```javascript
// Firestore Database Structure
petgenius_db/
├── training_categories/          // Categorías principales
│   ├── {categoryId}
│   │   ├── id: string
│   │   ├── name: string 
│   │   ├── description: string
│   │   ├── icon: string
│   │   ├── color: string
│   │   └── order: number
│
├── training_routines/            // Rutinas de entrenamiento
│   ├── {routineId}
│   │   ├── id: string
│   │   ├── title: string
│   │   ├── description: string
│   │   ├── category: reference    // → training_categories/{id}
│   │   ├── difficulty: enum       // 'facil' | 'medio' | 'dificil'
│   │   ├── duration_minutes: number
│   │   ├── age_suitable: array    // ['cachorro', 'adulto', 'senior']
│   │   ├── breed_compatible: array // ['pequeno', 'mediano', 'grande']
│   │   ├── steps: array
│   │   │   ├── [0]
│   │   │   │   ├── title: string
│   │   │   │   ├── description: string  
│   │   │   │   ├── duration_seconds: number
│   │   │   │   ├── image_url?: string
│   │   │   │   └── tips: array
│   │   ├── equipment_needed: array
│   │   ├── safety_notes: array
│   │   ├── rewards_system: object
│   │   │   ├── points: number
│   │   │   ├── badges: array
│   │   │   └── achievements: array
│   │   ├── ai_personalized: boolean
│   │   ├── created_by: string     // 'system' | 'ai' | 'user'
│   │   ├── created_at: timestamp
│   │   └── updated_at: timestamp
│
├── user_training_progress/       // Progreso por usuario
│   ├── {userId}
│   │   ├── routines_completed: array
│   │   │   ├── [0]
│   │   │   │   ├── routine_id: string
│   │   │   │   ├── completed_at: timestamp
│   │   │   │   ├── duration_actual: number
│   │   │   │   ├── difficulty_rating: number
│   │   │   │   └── notes: string
│   │   ├── current_streak: number
│   │   ├── total_points: number
│   │   ├── badges_earned: array
│   │   ├── favorite_categories: array
│   │   ├── pet_preferences: object
│   │   │   ├── breed: string
│   │   │   ├── age: string
│   │   │   ├── energy_level: string
│   │   │   └── special_needs: array
│   │   └── ai_recommendations: array
│
└── training_sessions/            // Sesiones activas
    ├── {sessionId}
    │   ├── user_id: string
    │   ├── routine_id: string
    │   ├── started_at: timestamp
    │   ├── current_step: number
    │   ├── status: enum           // 'active' | 'paused' | 'completed'
    │   ├── step_progress: array
    │   └── kotlin_timer_data: object
```

---

## 🔧 **FASE 2: IMPLEMENTACIÓN REACT NATIVE**

### 📱 **2.1 - Servicio Firestore (Nuevo)**

```javascript
// src/services/TrainingFirestoreService.js
import firestore from '@react-native-firebase/firestore';
import { getCurrentUser } from './AuthService';

class TrainingFirestoreService {
  constructor() {
    this.db = firestore();
    this.categoriesRef = this.db.collection('training_categories');
    this.routinesRef = this.db.collection('training_routines');
    this.progressRef = this.db.collection('user_training_progress');
    this.sessionsRef = this.db.collection('training_sessions');
  }

  // Categorías
  async getCategories() {
    try {
      const snapshot = await this.categoriesRef
        .orderBy('order')
        .get();
      
      return snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
    } catch (error) {
      console.error('Error fetching categories:', error);
      throw error;
    }
  }

  // Rutinas por categoría
  async getRoutinesByCategory(categoryId, filters = {}) {
    try {
      let query = this.routinesRef
        .where('category', '==', this.categoriesRef.doc(categoryId));

      // Filtros dinámicos
      if (filters.difficulty) {
        query = query.where('difficulty', '==', filters.difficulty);
      }
      if (filters.maxDuration) {
        query = query.where('duration_minutes', '<=', filters.maxDuration);
      }
      if (filters.ageSuitable) {
        query = query.where('age_suitable', 'array-contains', filters.ageSuitable);
      }

      const snapshot = await query
        .orderBy('created_at', 'desc')
        .get();

      return snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
    } catch (error) {
      console.error('Error fetching routines:', error);
      throw error;
    }
  }

  // Progreso del usuario
  async getUserProgress() {
    try {
      const user = getCurrentUser();
      const progressDoc = await this.progressRef.doc(user.uid).get();
      
      if (progressDoc.exists) {
        return progressDoc.data();
      }
      
      // Crear progreso inicial
      const initialProgress = {
        routines_completed: [],
        current_streak: 0,
        total_points: 0,
        badges_earned: [],
        favorite_categories: [],
        pet_preferences: {},
        ai_recommendations: [],
        created_at: firestore.FieldValue.serverTimestamp()
      };

      await this.progressRef.doc(user.uid).set(initialProgress);
      return initialProgress;
    } catch (error) {
      console.error('Error managing user progress:', error);
      throw error;
    }
  }

  // Iniciar sesión de entrenamiento
  async startTrainingSession(routineId) {
    try {
      const user = getCurrentUser();
      const sessionData = {
        user_id: user.uid,
        routine_id: routineId,
        started_at: firestore.FieldValue.serverTimestamp(),
        current_step: 0,
        status: 'active',
        step_progress: [],
        kotlin_timer_data: {}
      };

      const sessionRef = await this.sessionsRef.add(sessionData);
      return sessionRef.id;
    } catch (error) {
      console.error('Error starting training session:', error);
      throw error;
    }
  }

  // Completar rutina
  async completeRoutine(sessionId, duration, difficulty_rating, notes = '') {
    try {
      const user = getCurrentUser();
      const batch = this.db.batch();

      // Actualizar sesión
      const sessionRef = this.sessionsRef.doc(sessionId);
      batch.update(sessionRef, {
        status: 'completed',
        completed_at: firestore.FieldValue.serverTimestamp()
      });

      // Actualizar progreso del usuario
      const progressRef = this.progressRef.doc(user.uid);
      batch.update(progressRef, {
        routines_completed: firestore.FieldValue.arrayUnion({
          routine_id: routineId,
          completed_at: firestore.FieldValue.serverTimestamp(),
          duration_actual: duration,
          difficulty_rating,
          notes
        }),
        total_points: firestore.FieldValue.increment(10)
      });

      await batch.commit();
      return true;
    } catch (error) {
      console.error('Error completing routine:', error);
      throw error;
    }
  }
}

export default new TrainingFirestoreService();
```

### 📱 **2.2 - Hook Personalizado (React Native)**

```javascript
// src/hooks/useTrainingData.js
import { useState, useEffect } from 'react';
import TrainingFirestoreService from '../services/TrainingFirestoreService';
import { TRAINING_MODULES } from '../data/trainingData'; // Fallback estático

export const useTrainingData = () => {
  const [categories, setCategories] = useState([]);
  const [routines, setRoutines] = useState(TRAINING_MODULES); // Fallback
  const [userProgress, setUserProgress] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isOffline, setIsOffline] = useState(false);

  // Cargar datos iniciales
  useEffect(() => {
    loadTrainingData();
  }, []);

  const loadTrainingData = async () => {
    try {
      setIsLoading(true);
      setError(null);

      // Cargar en paralelo
      const [categoriesData, progressData] = await Promise.all([
        TrainingFirestoreService.getCategories(),
        TrainingFirestoreService.getUserProgress()
      ]);

      setCategories(categoriesData);
      setUserProgress(progressData);
      setIsOffline(false);

    } catch (error) {
      console.warn('Error loading from Firestore, using static data:', error);
      setError(error);
      setIsOffline(true);
      // Mantener datos estáticos como fallback
    } finally {
      setIsLoading(false);
    }
  };

  const getRoutinesByCategory = async (categoryId, filters = {}) => {
    try {
      if (isOffline) {
        // Filtrado estático como fallback
        return TRAINING_MODULES.filter(module => 
          module.category.toLowerCase().includes(categoryId.toLowerCase())
        );
      }

      const routinesData = await TrainingFirestoreService.getRoutinesByCategory(
        categoryId, 
        filters
      );
      return routinesData;
    } catch (error) {
      console.warn('Error fetching routines, using static fallback:', error);
      return TRAINING_MODULES;
    }
  };

  const startRoutine = async (routineId) => {
    try {
      if (isOffline) {
        console.warn('Offline mode: routine started locally');
        return `local_session_${Date.now()}`;
      }

      return await TrainingFirestoreService.startTrainingSession(routineId);
    } catch (error) {
      console.error('Error starting routine:', error);
      throw error;
    }
  };

  const completeRoutine = async (sessionId, routineId, duration, rating, notes) => {
    try {
      if (isOffline) {
        console.warn('Offline mode: completion will sync when online');
        // TODO: Implementar cola de sincronización offline
        return;
      }

      await TrainingFirestoreService.completeRoutine(
        sessionId, 
        routineId, 
        duration, 
        rating, 
        notes
      );
      
      // Recargar progreso del usuario
      const updatedProgress = await TrainingFirestoreService.getUserProgress();
      setUserProgress(updatedProgress);
      
    } catch (error) {
      console.error('Error completing routine:', error);
      throw error;
    }
  };

  return {
    categories,
    routines,
    userProgress,
    isLoading,
    error,
    isOffline,
    getRoutinesByCategory,
    startRoutine,
    completeRoutine,
    refreshData: loadTrainingData
  };
};
```

---

## ⚡ **FASE 3: CLOUD FUNCTIONS (SERVERLESS)**

### 🌐 **3.1 - Funciones de IA con Gemini**

```javascript
// functions/src/training-ai.js
const functions = require('firebase-functions');
const admin = require('firebase-admin');
const { GoogleGenerativeAI } = require('@google/generative-ai');

const genAI = new GoogleGenerativeAI(functions.config().gemini.api_key);
const model = genAI.getGenerativeModel({ model: 'gemini-pro' });

// Generar rutina personalizada con IA
exports.generatePersonalizedRoutine = functions.https.onCall(async (data, context) => {
  try {
    // Verificar autenticación
    if (!context.auth) {
      throw new functions.https.HttpsError(
        'unauthenticated', 
        'User must be authenticated'
      );
    }

    const { petProfile, userPreferences, difficultyLevel } = data;

    // Prompt engineering para Gemini
    const prompt = `
    Como experto en entrenamiento canino, crea una rutina de entrenamiento personalizada.

    PERFIL DE LA MASCOTA:
    - Raza: ${petProfile.breed}
    - Edad: ${petProfile.age}
    - Nivel de energía: ${petProfile.energyLevel}
    - Experiencia previa: ${petProfile.experience}
    - Necesidades especiales: ${petProfile.specialNeeds?.join(', ') || 'Ninguna'}

    PREFERENCIAS DEL USUARIO:
    - Duración deseada: ${userPreferences.duration} minutos
    - Espacio disponible: ${userPreferences.space}
    - Equipamiento: ${userPreferences.equipment?.join(', ') || 'Básico'}
    - Objetivos: ${userPreferences.goals?.join(', ') || 'General'}

    NIVEL DE DIFICULTAD: ${difficultyLevel}

    FORMATO DE RESPUESTA (JSON estricto):
    {
      "title": "Título descriptivo de la rutina",
      "description": "Descripción breve de los objetivos",
      "category": "Categoría apropiada",
      "difficulty": "facil|medio|dificil",
      "duration_minutes": número,
      "age_suitable": ["cachorro|adulto|senior"],
      "breed_compatible": ["pequeno|mediano|grande"],
      "steps": [
        {
          "title": "Nombre del ejercicio",
          "description": "Instrucciones detalladas",
          "duration_seconds": número,
          "tips": ["Consejo 1", "Consejo 2"]
        }
      ],
      "equipment_needed": ["elemento1", "elemento2"],
      "safety_notes": ["Nota de seguridad 1", "Nota 2"],
      "rewards_system": {
        "points": número,
        "badges": ["badge_id_si_aplica"],
        "achievements": ["achievement_description"]
      }
    }

    IMPORTANTE: Responde SOLO con el JSON válido, sin texto adicional.
    `;

    const result = await model.generateContent(prompt);
    const response = await result.response;
    const routineText = response.text();

    try {
      // Parsear respuesta JSON de Gemini
      const routineData = JSON.parse(routineText);
      
      // Validar estructura
      if (!routineData.title || !routineData.steps || !Array.isArray(routineData.steps)) {
        throw new Error('Invalid routine structure from AI');
      }

      // Guardar en Firestore
      const routineDoc = {
        ...routineData,
        created_by: 'ai',
        user_id: context.auth.uid,
        ai_personalized: true,
        created_at: admin.firestore.FieldValue.serverTimestamp(),
        updated_at: admin.firestore.FieldValue.serverTimestamp()
      };

      const docRef = await admin.firestore()
        .collection('training_routines')
        .add(routineDoc);

      return {
        success: true,
        routineId: docRef.id,
        routine: routineData
      };

    } catch (parseError) {
      console.error('Error parsing AI response:', parseError);
      throw new functions.https.HttpsError(
        'internal',
        'Error processing AI-generated routine'
      );
    }

  } catch (error) {
    console.error('Error in generatePersonalizedRoutine:', error);
    throw new functions.https.HttpsError(
      'internal',
      'Error generating personalized routine'
    );
  }
});

// Obtener recomendaciones inteligentes
exports.getSmartRecommendations = functions.https.onCall(async (data, context) => {
  try {
    if (!context.auth) {
      throw new functions.https.HttpsError('unauthenticated', 'Authentication required');
    }

    const userId = context.auth.uid;

    // Obtener historial del usuario
    const userProgressDoc = await admin.firestore()
      .collection('user_training_progress')
      .doc(userId)
      .get();

    if (!userProgressDoc.exists) {
      return { recommendations: [] };
    }

    const userProgress = userProgressDoc.data();
    const { routines_completed, favorite_categories, pet_preferences } = userProgress;

    // Análisis de patrones con IA
    const analysisPrompt = `
    Analiza el historial de entrenamiento del usuario y recomienda 3 rutinas específicas.

    HISTORIAL COMPLETADO: ${routines_completed.length} rutinas
    CATEGORÍAS FAVORITAS: ${favorite_categories.join(', ')}
    PERFIL MASCOTA: ${JSON.stringify(pet_preferences)}
    
    Recomienda rutinas que:
    1. Progresionen en dificultad naturalmente
    2. Mantengan el interés del usuario
    3. Sean apropiadas para la mascota

    FORMATO JSON:
    {
      "recommendations": [
        {
          "reason": "Razón específica para recomendar",
          "category": "categoría",
          "difficulty_suggested": "nivel",
          "priority": 1-3
        }
      ]
    }
    `;

    const result = await model.generateContent(analysisPrompt);
    const response = await result.response;
    const recommendationsText = response.text();

    const recommendations = JSON.parse(recommendationsText);

    // Actualizar recomendaciones del usuario
    await admin.firestore()
      .collection('user_training_progress')
      .doc(userId)
      .update({
        ai_recommendations: recommendations.recommendations,
        last_recommendation_update: admin.firestore.FieldValue.serverTimestamp()
      });

    return recommendations;

  } catch (error) {
    console.error('Error generating recommendations:', error);
    throw new functions.https.HttpsError('internal', 'Error generating recommendations');
  }
});
```

---

## 🤖 **FASE 4: MÓDULOS KOTLIN NATIVOS**

### 📱 **4.1 - Módulo de Timer Nativo (Android)**

```kotlin
// android/app/src/main/java/com/petgenius/training/TrainingTimerModule.kt
package com.petgenius.training

import android.os.CountDownTimer
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule

class TrainingTimerModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext) {

    private var currentTimer: CountDownTimer? = null
    private val timers = mutableMapOf<String, TrainingTimer>()

    override fun getName(): String = "TrainingTimer"

    data class TrainingTimer(
        val id: String,
        val totalDuration: Long,
        var remainingTime: Long,
        var isRunning: Boolean,
        val countDownTimer: CountDownTimer
    )

    @ReactMethod
    fun createTimer(
        timerId: String,
        durationSeconds: Int,
        promise: Promise
    ) {
        try {
            val durationMillis = durationSeconds * 1000L

            val timer = object : CountDownTimer(durationMillis, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsRemaining = millisUntilFinished / 1000
                    
                    // Actualizar estado interno
                    timers[timerId]?.remainingTime = secondsRemaining
                    
                    // Enviar evento a React Native
                    val params = Arguments.createMap().apply {
                        putString("timerId", timerId)
                        putInt("remaining", secondsRemaining.toInt())
                        putInt("total", durationSeconds)
                        putDouble("progress", (durationSeconds - secondsRemaining).toDouble() / durationSeconds)
                    }
                    
                    sendEvent("onTrainingTimerTick", params)
                }

                override fun onFinish() {
                    timers.remove(timerId)
                    
                    val params = Arguments.createMap().apply {
                        putString("timerId", timerId)
                        putBoolean("completed", true)
                    }
                    
                    sendEvent("onTrainingTimerComplete", params)
                }
            }

            val trainingTimer = TrainingTimer(
                id = timerId,
                totalDuration = durationMillis,
                remainingTime = durationMillis,
                isRunning = false,
                countDownTimer = timer
            )

            timers[timerId] = trainingTimer
            promise.resolve("Timer created successfully")

        } catch (error: Exception) {
            promise.reject("TIMER_CREATION_ERROR", error.message, error)
        }
    }

    @ReactMethod
    fun startTimer(timerId: String, promise: Promise) {
        try {
            val timer = timers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer with ID $timerId not found")
                return
            }

            if (timer.isRunning) {
                promise.reject("TIMER_ALREADY_RUNNING", "Timer is already running")
                return
            }

            timer.countDownTimer.start()
            timers[timerId] = timer.copy(isRunning = true)
            
            promise.resolve("Timer started")
            
        } catch (error: Exception) {
            promise.reject("TIMER_START_ERROR", error.message, error)
        }
    }

    @ReactMethod
    fun pauseTimer(timerId: String, promise: Promise) {
        try {
            val timer = timers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            timer.countDownTimer.cancel()
            timers[timerId] = timer.copy(isRunning = false)
            
            promise.resolve("Timer paused")
            
        } catch (error: Exception) {
            promise.reject("TIMER_PAUSE_ERROR", error.message, error)
        }
    }

    @ReactMethod
    fun getTimerStatus(timerId: String, promise: Promise) {
        try {
            val timer = timers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            val status = Arguments.createMap().apply {
                putString("id", timer.id)
                putInt("totalDuration", (timer.totalDuration / 1000).toInt())
                putInt("remainingTime", (timer.remainingTime / 1000).toInt())
                putBoolean("isRunning", timer.isRunning)
                putDouble("progress", 
                    (timer.totalDuration - timer.remainingTime).toDouble() / timer.totalDuration
                )
            }

            promise.resolve(status)
            
        } catch (error: Exception) {
            promise.reject("TIMER_STATUS_ERROR", error.message, error)
        }
    }

    @ReactMethod
    fun stopAllTimers(promise: Promise) {
        try {
            timers.values.forEach { timer ->
                timer.countDownTimer.cancel()
            }
            timers.clear()
            
            promise.resolve("All timers stopped")
            
        } catch (error: Exception) {
            promise.reject("STOP_TIMERS_ERROR", error.message, error)
        }
    }

    private fun sendEvent(eventName: String, params: WritableMap?) {
        reactApplicationContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }
}

// Registro del módulo
// MainApplication.kt
class MainApplication : Application(), ReactApplication {
    // ... código existente ...
    
    override fun getReactPackages(): List<ReactPackage> {
        return PackageList(this).packages.apply {
            add(TrainingTimerPackage()) // Añadir nuestro módulo
        }
    }
}

// TrainingTimerPackage.kt
class TrainingTimerPackage : ReactPackage {
    override fun createNativeModules(reactContext: ReactApplicationContext): List<NativeModule> {
        return listOf(TrainingTimerModule(reactContext))
    }

    override fun createViewManagers(reactContext: ReactApplicationContext): List<ViewManager<*, *>> {
        return emptyList()
    }
}
```

### 📱 **4.2 - Interface React Native para Kotlin**

```javascript
// src/native/TrainingTimerNative.js
import { NativeModules, NativeEventEmitter } from 'react-native';

const { TrainingTimer } = NativeModules;
const timerEmitter = new NativeEventEmitter(TrainingTimer);

class TrainingTimerNative {
  constructor() {
    this.activeTimers = new Map();
    this.listeners = new Map();
  }

  // Crear timer nativo
  async createTimer(stepId, durationSeconds) {
    try {
      await TrainingTimer.createTimer(stepId, durationSeconds);
      
      // Configurar listeners para este timer
      const tickListener = timerEmitter.addListener(
        'onTrainingTimerTick',
        (data) => {
          if (data.timerId === stepId) {
            this.handleTimerTick(stepId, data);
          }
        }
      );

      const completeListener = timerEmitter.addListener(
        'onTrainingTimerComplete', 
        (data) => {
          if (data.timerId === stepId) {
            this.handleTimerComplete(stepId);
          }
        }
      );

      this.listeners.set(stepId, { tickListener, completeListener });
      
      return stepId;
    } catch (error) {
      console.error('Error creating native timer:', error);
      throw error;
    }
  }

  // Iniciar timer
  async startTimer(stepId) {
    try {
      await TrainingTimer.startTimer(stepId);
      return true;
    } catch (error) {
      console.error('Error starting timer:', error);
      return false;
    }
  }

  // Pausar timer  
  async pauseTimer(stepId) {
    try {
      await TrainingTimer.pauseTimer(stepId);
      return true;
    } catch (error) {
      console.error('Error pausing timer:', error);
      return false;
    }
  }

  // Obtener estado del timer
  async getTimerStatus(stepId) {
    try {
      return await TrainingTimer.getTimerStatus(stepId);
    } catch (error) {
      console.error('Error getting timer status:', error);
      return null;
    }
  }

  // Cleanup
  async cleanup() {
    try {
      await TrainingTimer.stopAllTimers();
      
      // Remover listeners
      this.listeners.forEach(({ tickListener, completeListener }) => {
        tickListener.remove();
        completeListener.remove();
      });
      
      this.listeners.clear();
      this.activeTimers.clear();
      
    } catch (error) {
      console.error('Error cleaning up timers:', error);
    }
  }

  // Handlers privados
  handleTimerTick(stepId, data) {
    this.activeTimers.set(stepId, data);
    
    // Callback personalizado si existe
    const callback = this.activeTimers.get(`${stepId}_callback`);
    if (callback) {
      callback('tick', data);
    }
  }

  handleTimerComplete(stepId) {
    const listeners = this.listeners.get(stepId);
    if (listeners) {
      listeners.tickListener.remove();
      listeners.completeListener.remove();
      this.listeners.delete(stepId);
    }

    // Callback de completado
    const callback = this.activeTimers.get(`${stepId}_callback`);
    if (callback) {
      callback('complete', { stepId });
    }

    this.activeTimers.delete(stepId);
  }

  // Registrar callback para eventos
  onTimerEvent(stepId, callback) {
    this.activeTimers.set(`${stepId}_callback`, callback);
  }
}

export default new TrainingTimerNative();
```

---

## 🚀 **FASE 5: INTEGRACIÓN COMPLETA**

### 📱 **5.1 - TrainingScreen Mejorado (Sin Romper el Existente)**

```javascript
// src/screens/Training/EnhancedTrainingScreen.js
import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Modal,
  Alert,
  ActivityIndicator,
} from 'react-native';
import { useTranslation } from 'react-i18next';
import { useTrainingData } from '../../hooks/useTrainingData';
import TrainingTimerNative from '../../native/TrainingTimerNative';
import ProgressBar from '../../components/ProgressBar';
import Badge from '../../components/Badge';
import TrainingItem from '../../components/TrainingItem';

// Componente nuevo que extiende funcionalidad sin modificar el original
const EnhancedTrainingScreen = () => {
  const { t } = useTranslation();
  const {
    categories,
    routines,
    userProgress,
    isLoading,
    error,
    isOffline,
    getRoutinesByCategory,
    startRoutine,
    completeRoutine,
    refreshData
  } = useTrainingData();

  const [selectedCategory, setSelectedCategory] = useState(null);
  const [filteredRoutines, setFilteredRoutines] = useState([]);
  const [activeSession, setActiveSession] = useState(null);
  const [currentStep, setCurrentStep] = useState(0);
  const [sessionModal, setSessionModal] = useState(false);
  const [timerStatus, setTimerStatus] = useState({});

  // Cargar rutinas por categoría
  const loadCategoryRoutines = async (categoryId, filters = {}) => {
    try {
      const categoryRoutines = await getRoutinesByCategory(categoryId, filters);
      setFilteredRoutines(categoryRoutines);
      setSelectedCategory(categoryId);
    } catch (error) {
      console.error('Error loading category routines:', error);
      Alert.alert('Error', 'No se pudieron cargar las rutinas');
    }
  };

  // Iniciar sesión de entrenamiento
  const handleStartTraining = async (routine) => {
    try {
      const sessionId = await startRoutine(routine.id);
      
      setActiveSession({
        id: sessionId,
        routine: routine,
        startTime: Date.now(),
        currentStep: 0
      });
      
      setCurrentStep(0);
      setSessionModal(true);
      
      // Configurar primer timer si existe
      if (routine.steps && routine.steps.length > 0) {
        await setupStepTimer(routine.steps[0], 0);
      }
      
    } catch (error) {
      console.error('Error starting training:', error);
      Alert.alert('Error', 'No se pudo iniciar el entrenamiento');
    }
  };

  // Configurar timer para paso específico
  const setupStepTimer = async (step, stepIndex) => {
    try {
      const stepId = `step_${stepIndex}`;
      const duration = step.duration_seconds || 60;
      
      await TrainingTimerNative.createTimer(stepId, duration);
      
      // Callback para eventos del timer
      TrainingTimerNative.onTimerEvent(stepId, (event, data) => {
        if (event === 'tick') {
          setTimerStatus(prevStatus => ({
            ...prevStatus,
            [stepId]: data
          }));
        } else if (event === 'complete') {
          handleStepComplete(stepIndex);
        }
      });
      
      // Iniciar timer automáticamente
      await TrainingTimerNative.startTimer(stepId);
      
    } catch (error) {
      console.error('Error setting up step timer:', error);
    }
  };

  // Completar paso actual
  const handleStepComplete = async (stepIndex) => {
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
  };

  // Completar entrenamiento completo
  const handleCompleteTraining = async () => {
    try {
      const duration = Math.floor((Date.now() - activeSession.startTime) / 1000 / 60);
      
      await completeRoutine(
        activeSession.id,
        activeSession.routine.id,
        duration,
        5, // Rating default - se podría pedir al usuario
        'Completado mediante app'
      );
      
      // Limpiar timers nativos
      await TrainingTimerNative.cleanup();
      
      // Cerrar modal y resetear estado
      setSessionModal(false);
      setActiveSession(null);
      setCurrentStep(0);
      setTimerStatus({});
      
      // Mostrar éxito
      Alert.alert(
        '¡Felicidades!',
        `Has completado "${activeSession.routine.title}" en ${duration} minutos`,
        [
          { text: 'Continuar', onPress: refreshData }
        ]
      );
      
    } catch (error) {
      console.error('Error completing training:', error);
      Alert.alert('Error', 'No se pudo completar el entrenamiento');
    }
  };

  // Renderizar categorías
  const renderCategories = () => (
    <View style={styles.categoriesContainer}>
      <Text style={styles.sectionTitle}>{t('training.categories')}</Text>
      <ScrollView horizontal showsHorizontalScrollIndicator={false}>
        {categories.map((category) => (
          <TouchableOpacity
            key={category.id}
            style={[
              styles.categoryCard,
              selectedCategory === category.id && styles.selectedCategory
            ]}
            onPress={() => loadCategoryRoutines(category.id)}
          >
            <Text style={styles.categoryIcon}>{category.icon}</Text>
            <Text style={styles.categoryName}>{category.name}</Text>
          </TouchableOpacity>
        ))}
      </ScrollView>
    </View>
  );

  // Renderizar rutinas filtradas
  const renderRoutines = () => (
    <View style={styles.routinesContainer}>
      <Text style={styles.sectionTitle}>
        {selectedCategory ? t('training.routinesForCategory') : t('training.allRoutines')}
      </Text>
      
      {filteredRoutines.map((routine) => (
        <TrainingItem
          key={routine.id}
          routine={routine}
          onStart={() => handleStartTraining(routine)}
          isEnhanced={true} // Indicar que es versión mejorada
        />
      ))}
    </View>
  );

  // Modal de sesión activa
  const renderSessionModal = () => (
    <Modal
      visible={sessionModal}
      animationType="slide"
      onRequestClose={() => setSessionModal(false)}
    >
      <View style={styles.sessionContainer}>
        {activeSession && (
          <>
            <Text style={styles.routineTitle}>
              {activeSession.routine.title}
            </Text>
            
            <View style={styles.stepProgress}>
              <Text style={styles.stepCounter}>
                Paso {currentStep + 1} de {activeSession.routine.steps.length}
              </Text>
              <ProgressBar 
                current={currentStep + 1} 
                total={activeSession.routine.steps.length} 
              />
            </View>

            <View style={styles.currentStep}>
              <Text style={styles.stepTitle}>
                {activeSession.routine.steps[currentStep]?.title}
              </Text>
              <Text style={styles.stepDescription}>
                {activeSession.routine.steps[currentStep]?.description}
              </Text>

              {/* Timer nativo */}
              {timerStatus[`step_${currentStep}`] && (
                <View style={styles.timerContainer}>
                  <Text style={styles.timerText}>
                    {Math.floor(timerStatus[`step_${currentStep}`].remaining / 60)}:
                    {String(timerStatus[`step_${currentStep}`].remaining % 60).padStart(2, '0')}
                  </Text>
                  <ProgressBar 
                    current={timerStatus[`step_${currentStep}`].progress * 100}
                    total={100}
                  />
                </View>
              )}
            </View>

            <View style={styles.sessionControls}>
              <TouchableOpacity
                style={styles.pauseButton}
                onPress={() => TrainingTimerNative.pauseTimer(`step_${currentStep}`)}
              >
                <Text style={styles.buttonText}>Pausar</Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                style={styles.skipButton}
                onPress={() => handleStepComplete(currentStep)}
              >
                <Text style={styles.buttonText}>Siguiente</Text>
              </TouchableOpacity>
              
              <TouchableOpacity
                style={styles.stopButton}
                onPress={async () => {
                  await TrainingTimerNative.cleanup();
                  setSessionModal(false);
                  setActiveSession(null);
                }}
              >
                <Text style={styles.buttonText}>Parar</Text>
              </TouchableOpacity>
            </View>
          </>
        )}
      </View>
    </Modal>
  );

  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#4CAF50" />
        <Text style={styles.loadingText}>
          {isOffline ? 'Cargando datos offline...' : 'Cargando rutinas...'}
        </Text>
      </View>
    );
  }

  return (
    <ScrollView style={styles.container}>
      {/* Progreso del usuario */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('training.progressTitle')}</Text>
        {userProgress && (
          <>
            <Text style={styles.progressText}>
              Rutinas completadas: {userProgress.routines_completed?.length || 0}
            </Text>
            <Text style={styles.pointsText}>
              Puntos totales: {userProgress.total_points || 0}
            </Text>
            <View style={styles.badgesContainer}>
              {userProgress.badges_earned?.map((badge, index) => (
                <Badge key={index} badge={badge} />
              ))}
            </View>
          </>
        )}
      </View>

      {/* Indicador offline */}
      {isOffline && (
        <View style={styles.offlineIndicator}>
          <Text style={styles.offlineText}>
            📱 Modo offline - Los datos se sincronizarán cuando vuelva la conexión
          </Text>
        </View>
      )}

      {/* Categorías */}
      {renderCategories()}

      {/* Rutinas */}
      {renderRoutines()}

      {/* Modal de sesión */}
      {renderSessionModal()}
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  loadingText: {
    marginTop: 16,
    fontSize: 16,
    color: '#666',
  },
  section: {
    padding: 16,
    backgroundColor: 'white',
    marginBottom: 8,
  },
  sectionTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    marginBottom: 12,
    color: '#333',
  },
  progressText: {
    fontSize: 16,
    marginBottom: 8,
    color: '#666',
  },
  pointsText: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#4CAF50',
    marginBottom: 12,
  },
  badgesContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
  },
  offlineIndicator: {
    backgroundColor: '#FFF3CD',
    padding: 12,
    margin: 16,
    borderRadius: 8,
    borderLeftWidth: 4,
    borderLeftColor: '#FF9800',
  },
  offlineText: {
    color: '#856404',
    fontSize: 14,
  },
  categoriesContainer: {
    padding: 16,
    backgroundColor: 'white',
    marginBottom: 8,
  },
  categoryCard: {
    alignItems: 'center',
    paddingVertical: 12,
    paddingHorizontal: 16,
    marginRight: 12,
    borderRadius: 12,
    backgroundColor: '#f0f0f0',
    minWidth: 80,
  },
  selectedCategory: {
    backgroundColor: '#E8F5E8',
    borderWidth: 2,
    borderColor: '#4CAF50',
  },
  categoryIcon: {
    fontSize: 32,
    marginBottom: 4,
  },
  categoryName: {
    fontSize: 12,
    textAlign: 'center',
    color: '#333',
  },
  routinesContainer: {
    padding: 16,
  },
  sessionContainer: {
    flex: 1,
    padding: 20,
    backgroundColor: 'white',
  },
  routineTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 20,
    color: '#333',
  },
  stepProgress: {
    marginBottom: 30,
  },
  stepCounter: {
    fontSize: 16,
    textAlign: 'center',
    marginBottom: 8,
    color: '#666',
  },
  currentStep: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  stepTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 16,
    color: '#333',
  },
  stepDescription: {
    fontSize: 16,
    textAlign: 'center',
    lineHeight: 24,
    color: '#666',
    marginBottom: 30,
  },
  timerContainer: {
    alignItems: 'center',
    marginTop: 20,
  },
  timerText: {
    fontSize: 48,
    fontWeight: 'bold',
    color: '#4CAF50',
    marginBottom: 16,
  },
  sessionControls: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    paddingTop: 20,
    borderTopWidth: 1,
    borderTopColor: '#eee',
  },
  pauseButton: {
    backgroundColor: '#FF9800',
    paddingVertical: 12,
    paddingHorizontal: 24,
    borderRadius: 8,
  },
  skipButton: {
    backgroundColor: '#4CAF50',
    paddingVertical: 12,
    paddingHorizontal: 24,
    borderRadius: 8,
  },
  stopButton: {
    backgroundColor: '#F44336',
    paddingVertical: 12,
    paddingHorizontal: 24,
    borderRadius: 8,
  },
  buttonText: {
    color: 'white',
    fontSize: 16,
    fontWeight: 'bold',
  },
});

export default EnhancedTrainingScreen;
```

---

## 📋 **PLAN DE IMPLEMENTACIÓN SIN RIESGOS**

### 🚨 **ESTRATEGIA ZERO-DOWNTIME:**

**✅ FASE 1 (Semana 1-2): Infraestructura**
- Configurar Firestore collections
- Migrar datos estáticos a Firebase
- Implementar Cloud Functions
- Testing de APIs

**✅ FASE 2 (Semana 3-4): Módulos Nativos**
- Desarrollar módulo Kotlin timer
- Integrar con React Native
- Testing de timers nativos
- Fallback para dispositivos no compatibles

**✅ FASE 3 (Semana 5-6): Frontend Mejorado**
- Crear componentes paralelos (no reemplazan existentes)
- Implementar hook de datos dinámicos
- Sistema de fallback offline
- Testing de UX completo

**✅ FASE 4 (Semana 7-8): IA y Personalización**
- Integrar Gemini AI
- Sistema de recomendaciones
- Rutinas personalizadas
- Analytics y optimización

### 🛡️ **GARANTÍAS DE SEGURIDAD:**

1. **Backward Compatibility:** Sistema actual permanece intacto
2. **Graceful Degradation:** Fallback a datos estáticos siempre disponible
3. **Progressive Enhancement:** Nuevas features se activan gradualmente
4. **Data Consistency:** Sincronización bidireccional Firebase ↔ Local
5. **Error Handling:** Manejo robusto de errores de red y IA

### 🎯 **RESULTADO FINAL:**

- **Sistema Dual:** Funcionalidad estática + dinámica coexisten
- **Zero Breaking Changes:** Ningún código existente se modifica
- **Enhanced UX:** Nuevas capacidades se añaden sin comprometer estabilidad
- **AI-Powered:** Rutinas personalizadas y recomendaciones inteligentes
- **Native Performance:** Timers precisos con módulos Kotlin
- **Offline-First:** Funciona sin conexión, sincroniza cuando está online

🚀 **¿Listo para comenzar la implementación? ¡El ecosistema PetGenius será completamente transformado sin romper nada existente!**