package com.petgenius.v2.domain.model

/**
 * Sealed class representing the result of an asynchronous operation.
 * 
 * This class provides a type-safe way to handle loading states, successful results,
 * and error scenarios throughout the application. It's commonly used in ViewModels
 * to represent the state of network operations, database queries, and AI API calls.
 * 
 * @param T The type of data expected on success
 */
sealed class Result<T> {
    /**
     * Represents a successful operation with data
     * @property data The successfully retrieved/processed data
     */
    data class Success<T>(val data: T) : Result<T>()
    
    /**
     * Represents a failed operation with error information
     * @property message Human-readable error message
     * @property exception Optional throwable for detailed error information
     */
    data class Error<T>(val message: String, val exception: Throwable? = null) : Result<T>()
    
    /**
     * Represents an ongoing operation
     */
    class Loading<T> : Result<T>()
    
    /**
     * Utility functions for Result handling
     */
    companion object {
        /**
         * Creates a Success result
         */
        fun <T> success(data: T): Result<T> = Success(data)
        
        /**
         * Creates an Error result with message only
         */
        fun <T> error(message: String): Result<T> = Error(message)
        
        /**
         * Creates an Error result with message and exception
         */
        fun <T> error(message: String, exception: Throwable): Result<T> = Error(message, exception)
        
        /**
         * Creates a Loading result
         */
        fun <T> loading(): Result<T> = Loading()
    }
    
    /**
     * Checks if this result is a Success
     */
    fun isSuccess(): Boolean = this is Success
    
    /**
     * Checks if this result is an Error
     */
    fun isError(): Boolean = this is Error
    
    /**
     * Checks if this result is Loading
     */
    fun isLoading(): Boolean = this is Loading
    
    /**
     * Gets data if Success, null otherwise
     */
    fun getDataOrNull(): T? = if (this is Success) data else null
    
    /**
     * Gets error message if Error, null otherwise
     */
    fun getErrorMessageOrNull(): String? = if (this is Error) message else null
}