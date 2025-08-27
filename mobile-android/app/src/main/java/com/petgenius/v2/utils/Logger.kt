package com.petgenius.v2.utils

import android.util.Log

/**
 * Centralized logging utility for PetGenius application.
 * 
 * This object provides a consistent logging interface throughout the application,
 * with a standardized TAG for easy filtering in logcat. It wraps Android's Log
 * class to provide convenience methods for different log levels.
 * 
 * Usage:
 * ```
 * Logger.d("Debug message")
 * Logger.i("Info message") 
 * Logger.w("Warning message")
 * Logger.e("Error message", exception)
 * ```
 */
object Logger {
    private const val TAG = "PetGenius"
    
    /**
     * Logs a debug message.
     * Use for detailed information that is only of interest when diagnosing problems.
     * 
     * @param message The message to log
     */
    fun d(message: String) = Log.d(TAG, message)
    
    /**
     * Logs an error message with optional exception.
     * Use for error events that might still allow the application to continue running.
     * 
     * @param message The error message to log
     * @param throwable Optional exception/throwable for additional context
     */
    fun e(message: String, throwable: Throwable? = null) = Log.e(TAG, message, throwable)
    
    /**
     * Logs an informational message.
     * Use for general information about application flow.
     * 
     * @param message The message to log
     */
    fun i(message: String) = Log.i(TAG, message)
    
    /**
     * Logs a warning message.
     * Use for potentially harmful situations that are not necessarily errors.
     * 
     * @param message The warning message to log
     */
    fun w(message: String) = Log.w(TAG, message)
    
    /**
     * Logs a debug message with additional context.
     * Convenience method for debugging specific components.
     * 
     * @param component The component/class name for context
     * @param message The debug message
     */
    fun debug(component: String, message: String) = Log.d(TAG, "[$component] $message")
    
    /**
     * Logs an error with component context.
     * Convenience method for error logging with component identification.
     * 
     * @param component The component/class name for context
     * @param message The error message
     * @param throwable Optional exception for additional context
     */
    fun error(component: String, message: String, throwable: Throwable? = null) = 
        Log.e(TAG, "[$component] $message", throwable)
}