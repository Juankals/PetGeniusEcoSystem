package com.petgenius.training

import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule
import java.util.concurrent.ConcurrentHashMap

/**
 * Módulo Kotlin nativo para timers precisos de entrenamiento
 * 
 * Características:
 * - Timers múltiples simultáneos
 * - Persistencia entre pausa/resume de la app
 * - Eventos en tiempo real a React Native
 * - Manejo robusto de memoria
 * - Logging detallado para debug
 */
class TrainingTimerModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext) {

    companion object {
        private const val TAG = "TrainingTimerModule"
        private const val EVENT_TIMER_TICK = "onTrainingTimerTick"
        private const val EVENT_TIMER_COMPLETE = "onTrainingTimerComplete"
        private const val EVENT_TIMER_PAUSED = "onTrainingTimerPaused"
        private const val EVENT_TIMER_RESUMED = "onTrainingTimerResumed"
        private const val EVENT_TIMER_ERROR = "onTrainingTimerError"
    }

    override fun getName(): String = "TrainingTimer"

    // Storage thread-safe para múltiples timers
    private val activeTimers = ConcurrentHashMap<String, TrainingTimer>()
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Clase de datos para representar un timer de entrenamiento
     */
    data class TrainingTimer(
        val id: String,
        val originalDurationMs: Long,
        var remainingTimeMs: Long,
        var isRunning: Boolean,
        var isPaused: Boolean,
        val countDownTimer: CountDownTimer?,
        val createdAt: Long = System.currentTimeMillis(),
        var lastTickTime: Long = System.currentTimeMillis(),
        var pausedAt: Long = 0L
    ) {
        fun getRemainingSeconds(): Int = (remainingTimeMs / 1000).toInt()
        fun getTotalSeconds(): Int = (originalDurationMs / 1000).toInt()
        fun getProgressPercentage(): Double = 
            ((originalDurationMs - remainingTimeMs).toDouble() / originalDurationMs) * 100.0
        
        fun isExpired(): Boolean = remainingTimeMs <= 0
    }

    /**
     * Crear nuevo timer de entrenamiento
     * 
     * @param timerId ID único del timer
     * @param durationSeconds Duración en segundos
     * @param promise Promise para resultado
     */
    @ReactMethod
    fun createTimer(timerId: String, durationSeconds: Int, promise: Promise) {
        try {
            Log.d(TAG, "Creating timer: $timerId for ${durationSeconds}s")

            // Validar parámetros
            if (timerId.isBlank()) {
                promise.reject("INVALID_TIMER_ID", "Timer ID cannot be empty")
                return
            }

            if (durationSeconds <= 0) {
                promise.reject("INVALID_DURATION", "Duration must be positive")
                return
            }

            // Verificar si ya existe
            if (activeTimers.containsKey(timerId)) {
                Log.w(TAG, "Timer $timerId already exists, removing old one")
                stopTimer(timerId, Promise { /* ignore result */ })
            }

            val durationMs = durationSeconds * 1000L

            // Crear CountDownTimer
            val countDownTimer = object : CountDownTimer(durationMs, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    handleTimerTick(timerId, millisUntilFinished)
                }

                override fun onFinish() {
                    handleTimerComplete(timerId)
                }
            }

            val trainingTimer = TrainingTimer(
                id = timerId,
                originalDurationMs = durationMs,
                remainingTimeMs = durationMs,
                isRunning = false,
                isPaused = false,
                countDownTimer = countDownTimer
            )

            activeTimers[timerId] = trainingTimer
            
            Log.d(TAG, "Timer $timerId created successfully")
            promise.resolve(WritableNativeMap().apply {
                putString("timerId", timerId)
                putInt("duration", durationSeconds)
                putString("status", "created")
            })

        } catch (error: Exception) {
            Log.e(TAG, "Error creating timer $timerId", error)
            promise.reject("TIMER_CREATION_ERROR", error.message, error)
        }
    }

    /**
     * Iniciar timer
     */
    @ReactMethod
    fun startTimer(timerId: String, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer with ID $timerId not found")
                return
            }

            if (timer.isRunning) {
                Log.w(TAG, "Timer $timerId is already running")
                promise.reject("TIMER_ALREADY_RUNNING", "Timer is already running")
                return
            }

            // Iniciar timer
            timer.countDownTimer?.start()
            val updatedTimer = timer.copy(
                isRunning = true,
                isPaused = false,
                lastTickTime = System.currentTimeMillis()
            )
            activeTimers[timerId] = updatedTimer

            Log.d(TAG, "Timer $timerId started")
            
            // Enviar evento de inicio
            sendTimerEvent(EVENT_TIMER_TICK, timerId, updatedTimer)
            
            promise.resolve("Timer started successfully")

        } catch (error: Exception) {
            Log.e(TAG, "Error starting timer $timerId", error)
            promise.reject("TIMER_START_ERROR", error.message, error)
        }
    }

    /**
     * Pausar timer
     */
    @ReactMethod
    fun pauseTimer(timerId: String, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            if (!timer.isRunning || timer.isPaused) {
                promise.reject("TIMER_NOT_RUNNING", "Timer is not running")
                return
            }

            // Pausar timer
            timer.countDownTimer?.cancel()
            val updatedTimer = timer.copy(
                isRunning = false,
                isPaused = true,
                pausedAt = System.currentTimeMillis()
            )
            activeTimers[timerId] = updatedTimer

            Log.d(TAG, "Timer $timerId paused at ${updatedTimer.getRemainingSeconds()}s")
            
            // Enviar evento de pausa
            sendTimerEvent(EVENT_TIMER_PAUSED, timerId, updatedTimer)
            
            promise.resolve("Timer paused successfully")

        } catch (error: Exception) {
            Log.e(TAG, "Error pausing timer $timerId", error)
            promise.reject("TIMER_PAUSE_ERROR", error.message, error)
        }
    }

    /**
     * Reanudar timer pausado
     */
    @ReactMethod
    fun resumeTimer(timerId: String, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            if (!timer.isPaused) {
                promise.reject("TIMER_NOT_PAUSED", "Timer is not paused")
                return
            }

            // Crear nuevo CountDownTimer con tiempo restante
            val newCountDownTimer = object : CountDownTimer(timer.remainingTimeMs, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    handleTimerTick(timerId, millisUntilFinished)
                }

                override fun onFinish() {
                    handleTimerComplete(timerId)
                }
            }

            newCountDownTimer.start()
            
            val updatedTimer = timer.copy(
                isRunning = true,
                isPaused = false,
                countDownTimer = newCountDownTimer,
                lastTickTime = System.currentTimeMillis()
            )
            activeTimers[timerId] = updatedTimer

            Log.d(TAG, "Timer $timerId resumed with ${updatedTimer.getRemainingSeconds()}s remaining")
            
            // Enviar evento de reanudación
            sendTimerEvent(EVENT_TIMER_RESUMED, timerId, updatedTimer)
            
            promise.resolve("Timer resumed successfully")

        } catch (error: Exception) {
            Log.e(TAG, "Error resuming timer $timerId", error)
            promise.reject("TIMER_RESUME_ERROR", error.message, error)
        }
    }

    /**
     * Detener timer completamente
     */
    @ReactMethod
    fun stopTimer(timerId: String, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            // Cancelar timer y remover
            timer.countDownTimer?.cancel()
            activeTimers.remove(timerId)

            Log.d(TAG, "Timer $timerId stopped and removed")
            promise.resolve("Timer stopped successfully")

        } catch (error: Exception) {
            Log.e(TAG, "Error stopping timer $timerId", error)
            promise.reject("TIMER_STOP_ERROR", error.message, error)
        }
    }

    /**
     * Obtener estado actual del timer
     */
    @ReactMethod
    fun getTimerStatus(timerId: String, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            val status = createTimerStatusMap(timer)
            promise.resolve(status)

        } catch (error: Exception) {
            Log.e(TAG, "Error getting timer status $timerId", error)
            promise.reject("TIMER_STATUS_ERROR", error.message, error)
        }
    }

    /**
     * Obtener estado de todos los timers activos
     */
    @ReactMethod
    fun getAllTimersStatus(promise: Promise) {
        try {
            val allTimers = WritableNativeMap()
            
            activeTimers.forEach { (timerId, timer) ->
                allTimers.putMap(timerId, createTimerStatusMap(timer))
            }

            Log.d(TAG, "Retrieved status for ${activeTimers.size} active timers")
            promise.resolve(allTimers)

        } catch (error: Exception) {
            Log.e(TAG, "Error getting all timers status", error)
            promise.reject("ALL_TIMERS_STATUS_ERROR", error.message, error)
        }
    }

    /**
     * Detener todos los timers
     */
    @ReactMethod
    fun stopAllTimers(promise: Promise) {
        try {
            val timerCount = activeTimers.size
            
            activeTimers.values.forEach { timer ->
                timer.countDownTimer?.cancel()
            }
            activeTimers.clear()

            Log.d(TAG, "Stopped and removed $timerCount timers")
            promise.resolve("All $timerCount timers stopped")

        } catch (error: Exception) {
            Log.e(TAG, "Error stopping all timers", error)
            promise.reject("STOP_ALL_TIMERS_ERROR", error.message, error)
        }
    }

    /**
     * Añadir tiempo a un timer activo
     */
    @ReactMethod
    fun addTimeToTimer(timerId: String, additionalSeconds: Int, promise: Promise) {
        try {
            val timer = activeTimers[timerId]
            if (timer == null) {
                promise.reject("TIMER_NOT_FOUND", "Timer not found")
                return
            }

            if (additionalSeconds <= 0) {
                promise.reject("INVALID_TIME", "Additional time must be positive")
                return
            }

            val additionalMs = additionalSeconds * 1000L
            val wasRunning = timer.isRunning

            // Pausar timer actual si está corriendo
            if (wasRunning) {
                timer.countDownTimer?.cancel()
            }

            // Crear timer con tiempo adicional
            val newRemainingTime = timer.remainingTimeMs + additionalMs
            val newCountDownTimer = object : CountDownTimer(newRemainingTime, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    handleTimerTick(timerId, millisUntilFinished)
                }

                override fun onFinish() {
                    handleTimerComplete(timerId)
                }
            }

            val updatedTimer = timer.copy(
                remainingTimeMs = newRemainingTime,
                countDownTimer = newCountDownTimer,
                isRunning = wasRunning,
                lastTickTime = System.currentTimeMillis()
            )

            // Reiniciar si estaba corriendo
            if (wasRunning) {
                newCountDownTimer.start()
            }

            activeTimers[timerId] = updatedTimer

            Log.d(TAG, "Added ${additionalSeconds}s to timer $timerId. New remaining: ${updatedTimer.getRemainingSeconds()}s")
            
            // Enviar evento actualizado
            sendTimerEvent(EVENT_TIMER_TICK, timerId, updatedTimer)
            
            promise.resolve("Time added successfully")

        } catch (error: Exception) {
            Log.e(TAG, "Error adding time to timer $timerId", error)
            promise.reject("ADD_TIME_ERROR", error.message, error)
        }
    }

    /**
     * Manejo interno del tick del timer
     */
    private fun handleTimerTick(timerId: String, millisUntilFinished: Long) {
        mainHandler.post {
            try {
                val timer = activeTimers[timerId]
                if (timer != null) {
                    val updatedTimer = timer.copy(
                        remainingTimeMs = millisUntilFinished,
                        lastTickTime = System.currentTimeMillis()
                    )
                    activeTimers[timerId] = updatedTimer
                    
                    // Enviar evento solo cada segundo para optimizar performance
                    sendTimerEvent(EVENT_TIMER_TICK, timerId, updatedTimer)
                }
            } catch (error: Exception) {
                Log.e(TAG, "Error handling timer tick for $timerId", error)
                sendErrorEvent(timerId, "Error in timer tick: ${error.message}")
            }
        }
    }

    /**
     * Manejo interno de timer completado
     */
    private fun handleTimerComplete(timerId: String) {
        mainHandler.post {
            try {
                val timer = activeTimers[timerId]
                if (timer != null) {
                    // Marcar como completado
                    val completedTimer = timer.copy(
                        remainingTimeMs = 0L,
                        isRunning = false,
                        isPaused = false
                    )
                    
                    // Enviar evento de completado
                    sendTimerEvent(EVENT_TIMER_COMPLETE, timerId, completedTimer)
                    
                    // Remover del storage
                    activeTimers.remove(timerId)
                    
                    Log.d(TAG, "Timer $timerId completed and removed")
                }
            } catch (error: Exception) {
                Log.e(TAG, "Error handling timer completion for $timerId", error)
                sendErrorEvent(timerId, "Error completing timer: ${error.message}")
            }
        }
    }

    /**
     * Crear mapa de estado del timer
     */
    private fun createTimerStatusMap(timer: TrainingTimer): WritableMap {
        return WritableNativeMap().apply {
            putString("id", timer.id)
            putInt("totalDurationSeconds", timer.getTotalSeconds())
            putInt("remainingTimeSeconds", timer.getRemainingSeconds())
            putDouble("progressPercentage", timer.getProgressPercentage())
            putBoolean("isRunning", timer.isRunning)
            putBoolean("isPaused", timer.isPaused)
            putBoolean("isExpired", timer.isExpired())
            putDouble("createdAt", timer.createdAt.toDouble())
            putDouble("lastTickTime", timer.lastTickTime.toDouble())
        }
    }

    /**
     * Enviar evento de timer a React Native
     */
    private fun sendTimerEvent(eventName: String, timerId: String, timer: TrainingTimer) {
        try {
            val params = createTimerStatusMap(timer)
            sendEvent(eventName, params)
        } catch (error: Exception) {
            Log.e(TAG, "Error sending timer event $eventName for $timerId", error)
        }
    }

    /**
     * Enviar evento de error
     */
    private fun sendErrorEvent(timerId: String, errorMessage: String) {
        try {
            val params = WritableNativeMap().apply {
                putString("timerId", timerId)
                putString("error", errorMessage)
                putDouble("timestamp", System.currentTimeMillis().toDouble())
            }
            sendEvent(EVENT_TIMER_ERROR, params)
        } catch (error: Exception) {
            Log.e(TAG, "Error sending error event for $timerId", error)
        }
    }

    /**
     * Enviar evento genérico a React Native
     */
    private fun sendEvent(eventName: String, params: WritableMap?) {
        try {
            reactApplicationContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                .emit(eventName, params)
        } catch (error: Exception) {
            Log.e(TAG, "Error sending event $eventName", error)
        }
    }

    /**
     * Cleanup al destruir el módulo
     */
    override fun onCatalystInstanceDestroy() {
        super.onCatalystInstanceDestroy()
        
        Log.d(TAG, "Cleaning up TrainingTimerModule")
        
        // Cancelar todos los timers activos
        activeTimers.values.forEach { timer ->
            timer.countDownTimer?.cancel()
        }
        activeTimers.clear()
        
        Log.d(TAG, "TrainingTimerModule cleanup completed")
    }

    /**
     * Constantes exportadas a React Native
     */
    override fun getConstants(): MutableMap<String, Any> {
        return hashMapOf(
            "EVENT_TIMER_TICK" to EVENT_TIMER_TICK,
            "EVENT_TIMER_COMPLETE" to EVENT_TIMER_COMPLETE,
            "EVENT_TIMER_PAUSED" to EVENT_TIMER_PAUSED,
            "EVENT_TIMER_RESUMED" to EVENT_TIMER_RESUMED,
            "EVENT_TIMER_ERROR" to EVENT_TIMER_ERROR
        )
    }
}