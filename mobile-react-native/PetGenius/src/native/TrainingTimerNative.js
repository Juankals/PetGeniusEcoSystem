import { NativeModules, NativeEventEmitter, Platform } from 'react-native';

const { TrainingTimer } = NativeModules;

/**
 * Interface JavaScript para el módulo Kotlin nativo de timers
 * 
 * Proporciona:
 * - API simplificada para timers precisos
 * - Manejo automático de eventos nativos
 * - Fallback para iOS/Web
 * - Cache de estado local
 * - Cleanup automático
 */
class TrainingTimerNative {
  constructor() {
    this.isAvailable = Platform.OS === 'android' && TrainingTimer;
    this.activeTimers = new Map();
    this.eventListeners = new Map();
    this.eventCallbacks = new Map();
    
    if (this.isAvailable) {
      this.eventEmitter = new NativeEventEmitter(TrainingTimer);
      this.setupGlobalEventListeners();
      console.log('🤖 TrainingTimer nativo disponible (Android)');
    } else {
      console.log('📱 Usando fallback JavaScript para timers');
    }
  }

  /**
   * Configurar listeners globales de eventos nativos
   */
  setupGlobalEventListeners() {
    if (!this.isAvailable) return;

    const events = [
      'onTrainingTimerTick',
      'onTrainingTimerComplete', 
      'onTrainingTimerPaused',
      'onTrainingTimerResumed',
      'onTrainingTimerError'
    ];

    events.forEach(eventName => {
      const listener = this.eventEmitter.addListener(eventName, (data) => {
        this.handleNativeEvent(eventName, data);
      });
      
      this.eventListeners.set(eventName, listener);
    });

    console.log('📡 Event listeners configurados para timer nativo');
  }

  /**
   * Manejo centralizado de eventos nativos
   */
  handleNativeEvent(eventName, data) {
    const { id: timerId } = data;
    
    if (!timerId) {
      console.warn('❌ Evento sin timer ID:', eventName, data);
      return;
    }

    // Actualizar cache local
    this.activeTimers.set(timerId, {
      ...this.activeTimers.get(timerId),
      ...data,
      lastUpdate: Date.now()
    });

    // Ejecutar callbacks registrados
    const callback = this.eventCallbacks.get(timerId);
    if (callback && typeof callback === 'function') {
      try {
        switch (eventName) {
          case 'onTrainingTimerTick':
            callback('tick', data);
            break;
          case 'onTrainingTimerComplete':
            callback('complete', data);
            this.cleanup(timerId); // Auto-cleanup al completar
            break;
          case 'onTrainingTimerPaused':
            callback('paused', data);
            break;
          case 'onTrainingTimerResumed':
            callback('resumed', data);
            break;
          case 'onTrainingTimerError':
            callback('error', data);
            break;
        }
      } catch (error) {
        console.error('❌ Error ejecutando callback para', timerId, error);
      }
    }

    // Log para debug
    if (eventName !== 'onTrainingTimerTick') { // Evitar spam de logs
      console.log(`⏱️ Timer ${timerId}: ${eventName}`, data);
    }
  }

  /**
   * Crear nuevo timer
   * 
   * @param {string} timerId - ID único del timer
   * @param {number} durationSeconds - Duración en segundos
   * @param {function} onEvent - Callback para eventos (opcional)
   */
  async createTimer(timerId, durationSeconds, onEvent = null) {
    try {
      if (!timerId || typeof timerId !== 'string') {
        throw new Error('Timer ID debe ser un string válido');
      }

      if (!durationSeconds || durationSeconds <= 0) {
        throw new Error('Duración debe ser mayor a 0 segundos');
      }

      // Registrar callback si se proporciona
      if (onEvent && typeof onEvent === 'function') {
        this.eventCallbacks.set(timerId, onEvent);
      }

      let result;

      if (this.isAvailable) {
        // Usar timer nativo (Android)
        result = await TrainingTimer.createTimer(timerId, durationSeconds);
        console.log(`🤖 Timer nativo creado: ${timerId} (${durationSeconds}s)`);
      } else {
        // Fallback JavaScript
        result = this.createJSTimer(timerId, durationSeconds);
        console.log(`📱 Timer JavaScript creado: ${timerId} (${durationSeconds}s)`);
      }

      // Actualizar cache local
      this.activeTimers.set(timerId, {
        id: timerId,
        totalDurationSeconds: durationSeconds,
        remainingTimeSeconds: durationSeconds,
        isRunning: false,
        isPaused: false,
        progressPercentage: 0,
        createdAt: Date.now(),
        isNative: this.isAvailable
      });

      return result;

    } catch (error) {
      console.error('❌ Error creando timer:', error);
      throw new Error(`Error creando timer: ${error.message}`);
    }
  }

  /**
   * Iniciar timer
   */
  async startTimer(timerId) {
    try {
      const timerData = this.activeTimers.get(timerId);
      if (!timerData) {
        throw new Error(`Timer ${timerId} no existe`);
      }

      if (this.isAvailable) {
        await TrainingTimer.startTimer(timerId);
      } else {
        this.startJSTimer(timerId);
      }

      console.log(`▶️ Timer iniciado: ${timerId}`);
      return true;

    } catch (error) {
      console.error('❌ Error iniciando timer:', error);
      throw error;
    }
  }

  /**
   * Pausar timer
   */
  async pauseTimer(timerId) {
    try {
      const timerData = this.activeTimers.get(timerId);
      if (!timerData) {
        throw new Error(`Timer ${timerId} no existe`);
      }

      if (this.isAvailable) {
        await TrainingTimer.pauseTimer(timerId);
      } else {
        this.pauseJSTimer(timerId);
      }

      console.log(`⏸️ Timer pausado: ${timerId}`);
      return true;

    } catch (error) {
      console.error('❌ Error pausando timer:', error);
      throw error;
    }
  }

  /**
   * Reanudar timer pausado
   */
  async resumeTimer(timerId) {
    try {
      const timerData = this.activeTimers.get(timerId);
      if (!timerData) {
        throw new Error(`Timer ${timerId} no existe`);
      }

      if (this.isAvailable) {
        await TrainingTimer.resumeTimer(timerId);
      } else {
        this.resumeJSTimer(timerId);
      }

      console.log(`▶️ Timer reanudado: ${timerId}`);
      return true;

    } catch (error) {
      console.error('❌ Error reanudando timer:', error);
      throw error;
    }
  }

  /**
   * Detener timer completamente
   */
  async stopTimer(timerId) {
    try {
      if (this.isAvailable) {
        await TrainingTimer.stopTimer(timerId);
      } else {
        this.stopJSTimer(timerId);
      }

      this.cleanup(timerId);
      console.log(`⏹️ Timer detenido: ${timerId}`);
      return true;

    } catch (error) {
      console.error('❌ Error deteniendo timer:', error);
      throw error;
    }
  }

  /**
   * Obtener estado del timer
   */
  async getTimerStatus(timerId) {
    try {
      if (this.isAvailable) {
        const status = await TrainingTimer.getTimerStatus(timerId);
        this.activeTimers.set(timerId, { ...this.activeTimers.get(timerId), ...status });
        return status;
      } else {
        return this.activeTimers.get(timerId) || null;
      }
    } catch (error) {
      console.error('❌ Error obteniendo estado:', error);
      return null;
    }
  }

  /**
   * Añadir tiempo adicional al timer
   */
  async addTime(timerId, additionalSeconds) {
    try {
      if (!additionalSeconds || additionalSeconds <= 0) {
        throw new Error('Tiempo adicional debe ser mayor a 0');
      }

      if (this.isAvailable) {
        await TrainingTimer.addTimeToTimer(timerId, additionalSeconds);
      } else {
        this.addTimeToJSTimer(timerId, additionalSeconds);
      }

      console.log(`➕ Agregados ${additionalSeconds}s al timer ${timerId}`);
      return true;

    } catch (error) {
      console.error('❌ Error agregando tiempo:', error);
      throw error;
    }
  }

  /**
   * Obtener todos los timers activos
   */
  async getAllTimers() {
    try {
      if (this.isAvailable) {
        return await TrainingTimer.getAllTimersStatus();
      } else {
        const result = {};
        this.activeTimers.forEach((timer, timerId) => {
          result[timerId] = timer;
        });
        return result;
      }
    } catch (error) {
      console.error('❌ Error obteniendo todos los timers:', error);
      return {};
    }
  }

  /**
   * Detener todos los timers
   */
  async stopAllTimers() {
    try {
      if (this.isAvailable) {
        await TrainingTimer.stopAllTimers();
      } else {
        this.activeTimers.forEach((timer, timerId) => {
          this.stopJSTimer(timerId);
        });
      }

      this.cleanupAll();
      console.log('🧹 Todos los timers detenidos');
      return true;

    } catch (error) {
      console.error('❌ Error deteniendo todos los timers:', error);
      throw error;
    }
  }

  /**
   * FALLBACK JAVASCRIPT - Crear timer
   */
  createJSTimer(timerId, durationSeconds) {
    const timer = {
      id: timerId,
      totalDuration: durationSeconds,
      remainingTime: durationSeconds,
      intervalId: null,
      isRunning: false,
      isPaused: false,
      startTime: null
    };

    this.activeTimers.set(`${timerId}_js`, timer);
    return { timerId, duration: durationSeconds, status: 'created' };
  }

  /**
   * FALLBACK JAVASCRIPT - Iniciar timer
   */
  startJSTimer(timerId) {
    const timer = this.activeTimers.get(`${timerId}_js`);
    if (!timer) return;

    timer.isRunning = true;
    timer.isPaused = false;
    timer.startTime = Date.now();

    timer.intervalId = setInterval(() => {
      timer.remainingTime -= 1;
      
      const progress = ((timer.totalDuration - timer.remainingTime) / timer.totalDuration) * 100;
      
      // Simular evento nativo
      const eventData = {
        id: timerId,
        remainingTimeSeconds: timer.remainingTime,
        totalDurationSeconds: timer.totalDuration,
        progressPercentage: progress,
        isRunning: true
      };

      if (timer.remainingTime <= 0) {
        clearInterval(timer.intervalId);
        timer.isRunning = false;
        
        const callback = this.eventCallbacks.get(timerId);
        if (callback) callback('complete', eventData);
        
        this.cleanup(timerId);
      } else {
        const callback = this.eventCallbacks.get(timerId);
        if (callback) callback('tick', eventData);
      }
    }, 1000);
  }

  /**
   * FALLBACK JAVASCRIPT - Pausar timer
   */
  pauseJSTimer(timerId) {
    const timer = this.activeTimers.get(`${timerId}_js`);
    if (!timer) return;

    clearInterval(timer.intervalId);
    timer.isRunning = false;
    timer.isPaused = true;

    const callback = this.eventCallbacks.get(timerId);
    if (callback) {
      callback('paused', {
        id: timerId,
        remainingTimeSeconds: timer.remainingTime,
        isPaused: true
      });
    }
  }

  /**
   * FALLBACK JAVASCRIPT - Reanudar timer
   */
  resumeJSTimer(timerId) {
    const timer = this.activeTimers.get(`${timerId}_js`);
    if (!timer || !timer.isPaused) return;

    this.startJSTimer(timerId); // Reusar lógica de inicio
  }

  /**
   * FALLBACK JAVASCRIPT - Detener timer
   */
  stopJSTimer(timerId) {
    const timer = this.activeTimers.get(`${timerId}_js`);
    if (!timer) return;

    clearInterval(timer.intervalId);
    this.activeTimers.delete(`${timerId}_js`);
  }

  /**
   * FALLBACK JAVASCRIPT - Añadir tiempo
   */
  addTimeToJSTimer(timerId, additionalSeconds) {
    const timer = this.activeTimers.get(`${timerId}_js`);
    if (!timer) return;

    timer.remainingTime += additionalSeconds;
    timer.totalDuration += additionalSeconds;
  }

  /**
   * Cleanup de un timer específico
   */
  cleanup(timerId) {
    this.activeTimers.delete(timerId);
    this.activeTimers.delete(`${timerId}_js`);
    this.eventCallbacks.delete(timerId);
  }

  /**
   * Cleanup completo
   */
  cleanupAll() {
    this.activeTimers.clear();
    this.eventCallbacks.clear();
    
    // Limpiar listeners nativos
    if (this.isAvailable) {
      this.eventListeners.forEach((listener) => {
        listener?.remove();
      });
      this.eventListeners.clear();
    }
  }

  /**
   * Verificar si el timer es nativo
   */
  isNativeTimer(timerId) {
    const timer = this.activeTimers.get(timerId);
    return timer?.isNative || false;
  }

  /**
   * Obtener estadísticas del servicio
   */
  getStats() {
    return {
      isNativeAvailable: this.isAvailable,
      activeTimersCount: this.activeTimers.size,
      platform: Platform.OS,
      nativeTimersCount: Array.from(this.activeTimers.values())
        .filter(timer => timer.isNative).length,
      jsTimersCount: Array.from(this.activeTimers.values())
        .filter(timer => !timer.isNative).length
    };
  }
}

// Crear instancia singleton
const trainingTimerNative = new TrainingTimerNative();

export default trainingTimerNative;