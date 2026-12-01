package com.gte.meterreadingceneco.core.util


sealed class GenerationResult<T>(val data: T? = null) {
    class Loading<T>(data: T? = null): GenerationResult<T>(data)
    class Success<T>(data: T?): GenerationResult<T>(data)
    class Error<T>(data: T? = null): GenerationResult<T>(data)
}
